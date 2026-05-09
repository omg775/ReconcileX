const express = require('express');
const { Kafka } = require('kafkajs');
const { Sequelize, DataTypes } = require('sequelize');

const app = express();
app.use(express.json());

const PORT = process.env.PORT || 8083;
const KAFKA_BROKER = process.env.KAFKA_BROKER || 'localhost:29092';
const DB_URL = process.env.DB_URL || 'postgres://root:password@localhost:5432/reconcilex';

// Database setup
const sequelize = new Sequelize(DB_URL);

const Account = sequelize.define('Account', {
  id: { type: DataTypes.STRING, primaryKey: true },
  balance: { type: DataTypes.DECIMAL, defaultValue: 0.0 },
  currency: { type: DataTypes.STRING, allowNull: false }
});

const LedgerEntry = sequelize.define('LedgerEntry', {
  transactionId: { type: DataTypes.STRING, allowNull: false },
  accountId: { type: DataTypes.STRING, allowNull: false },
  amount: { type: DataTypes.DECIMAL, allowNull: false },
  type: { type: DataTypes.ENUM('DEBIT', 'CREDIT'), allowNull: false }
});

// Kafka setup
const kafka = new Kafka({
  clientId: 'erp-ledger-service',
  brokers: [KAFKA_BROKER]
});

const consumer = kafka.consumer({ groupId: 'erp-ledger-group' });

async function run() {
  await sequelize.sync();
  console.log('Database synced');

  await consumer.connect();
  await consumer.subscribe({ topic: 'PAYMENT_COMPLETED', fromBeginning: true });

  await consumer.run({
    eachMessage: async ({ topic, partition, message }) => {
      const event = JSON.parse(message.value.toString());
      console.log(`Received PAYMENT_COMPLETED event: ${JSON.stringify(event)}`);
      
      const transactionId = event.id;
      const amount = event.amount;
      const userId = event.userId;
      
      // Simulate double-entry
      try {
        await sequelize.transaction(async (t) => {
          // Debit Bank Account
          await LedgerEntry.create({ transactionId, accountId: 'BANK_ACCOUNT', amount, type: 'DEBIT' }, { transaction: t });
          
          // Credit User Account
          await LedgerEntry.create({ transactionId, accountId: userId, amount, type: 'CREDIT' }, { transaction: t });
          
          console.log(`Ledger entries created for transaction ${transactionId}`);
        });
      } catch (err) {
        console.error('Error processing ledger entry:', err);
      }
    },
  });

  app.listen(PORT, () => {
    console.log(`ERP Ledger Service listening on port ${PORT}`);
  });
}

run().catch(console.error);
