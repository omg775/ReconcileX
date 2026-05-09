const express = require('express');
const { Kafka } = require('kafkajs');
const { Parser } = require('json2csv');

const app = express();
app.use(express.json());

const PORT = process.env.PORT || 8084;
const KAFKA_BROKER = process.env.KAFKA_BROKER || 'localhost:29092';

// In-memory storage for demo purposes
const reports = [];

// Kafka setup
const kafka = new Kafka({
  clientId: 'reporting-service',
  brokers: [KAFKA_BROKER]
});

const consumer = kafka.consumer({ groupId: 'reporting-group' });

async function run() {
  await consumer.connect();
  await consumer.subscribe({ topic: 'RECONCILIATION_COMPLETED', fromBeginning: true });

  await consumer.run({
    eachMessage: async ({ topic, partition, message }) => {
      const event = JSON.parse(message.value.toString());
      console.log(`Received RECONCILIATION_COMPLETED event: ${JSON.stringify(event)}`);
      reports.push(event);
    },
  });

  app.get('/api/reports', (req, res) => {
    res.json(reports);
  });

  app.get('/api/reports/csv', (req, res) => {
    if (reports.length === 0) {
      return res.status(404).send('No reports available');
    }
    const fields = ['date', 'status'];
    const opts = { fields };
    try {
      const parser = new Parser(opts);
      const csv = parser.parse(reports);
      res.header('Content-Type', 'text/csv');
      res.attachment('reports.csv');
      return res.send(csv);
    } catch (err) {
      console.error(err);
      res.status(500).send('Error generating CSV');
    }
  });

  app.listen(PORT, () => {
    console.log(`Reporting Service listening on port ${PORT}`);
  });
}

run().catch(console.error);
