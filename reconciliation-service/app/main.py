from fastapi import FastAPI, BackgroundTasks
from pydantic import BaseModel
import json
from kafka import KafkaConsumer, KafkaProducer
import threading
import time
import os

app = FastAPI()

KAFKA_BROKER = os.getenv("KAFKA_BROKER", "localhost:29092")

# Producer setup
producer = KafkaProducer(
    bootstrap_servers=[KAFKA_BROKER],
    value_serializer=lambda v: json.dumps(v).encode('utf-8')
)

class ReconciliationRequest(BaseModel):
    date: str

@app.post("/api/reconciliation/start")
def start_reconciliation(request: ReconciliationRequest, background_tasks: BackgroundTasks):
    background_tasks.add_task(run_reconciliation_job, request.date)
    return {"message": "Reconciliation job started"}

def run_reconciliation_job(date: str):
    print(f"Starting reconciliation job for date {date}")
    # Simulating fetching internal and external records...
    time.sleep(2)
    
    # Mock mismatch detection
    mismatches = [
        {"transactionId": "txn-123", "type": "amount_difference", "internal": 100.0, "external": 105.0},
        {"transactionId": "txn-456", "type": "missing_external", "internal": 50.0, "external": None}
    ]
    
    # Publish results
    event = {
        "date": date,
        "mismatches": mismatches,
        "status": "COMPLETED"
    }
    producer.send('RECONCILIATION_COMPLETED', event)
    producer.flush()
    print("Reconciliation job completed")

def consume_payment_events():
    consumer = KafkaConsumer(
        'PAYMENT_COMPLETED',
        bootstrap_servers=[KAFKA_BROKER],
        auto_offset_reset='earliest',
        enable_auto_commit=True,
        group_id='reconciliation-group',
        value_deserializer=lambda x: json.loads(x.decode('utf-8'))
    )
    for message in consumer:
        event = message.value
        print(f"Received PAYMENT_COMPLETED event for recon: {event}")
        # Insert into internal bank_records table...

@app.on_event("startup")
def startup_event():
    # Start consumer in a background thread
    thread = threading.Thread(target=consume_payment_events, daemon=True)
    thread.start()

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8082)
