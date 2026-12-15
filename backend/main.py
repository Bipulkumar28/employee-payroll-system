from fastapi import FastAPI, Depends, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy.orm import Session
from uuid import UUID

from backend import models, schemas
from backend.database import engine, get_db
from backend.services.ai_engine import process_consultation

# Create DB tables (if they don't exist yet)
models.Base.metadata.create_all(bind=engine)

app = FastAPI(title="MedAssist AI API")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/")
def read_root():
    return {"message": "Welcome to MedAssist AI Backend"}

@app.post("/api/consultation/process", response_model=schemas.RecordResponse)
def process_conversation(request: schemas.ConsultationRequest, db: Session = Depends(get_db)):
    try:
        # Call the AI Engine
        record = process_consultation(request.transcript)
        record.patient_id = request.patient_id
        
        # Save to database
        db_consultation = models.Consultation(
            patient_id=UUID(request.patient_id),
            doctor_id=UUID(request.doctor_id),
            transcript=request.transcript,
            summary=record.consultation_summary,
            diagnosis=", ".join(record.suspected_conditions)
        )
        db.add(db_consultation)
        db.flush() # To get the consultation_id
        
        # Save symptoms
        for symp in record.symptoms:
            db.add(models.Symptom(
                consultation_id=db_consultation.consultation_id,
                symptom_name=symp.symptom,
                duration=symp.duration,
                severity=symp.severity
            ))
            
        # Save prescription
        for rx in record.prescription:
            db.add(models.Prescription(
                consultation_id=db_consultation.consultation_id,
                medicine_name=rx.medicine_name,
                dosage=rx.dosage,
                frequency=rx.frequency,
                duration=rx.duration
            ))
            
        # Save diagnostic tests
        for test in record.diagnostic_tests:
            db.add(models.DiagnosticTest(
                consultation_id=db_consultation.consultation_id,
                test_name=test.test_name,
                status="Pending",
                result=""
            ))
            
        db.commit()
        return schemas.RecordResponse(
            consultation_id=str(db_consultation.consultation_id),
            status="Success"
        )
    except Exception as e:
        db.rollback()
        raise HTTPException(status_code=500, detail=str(e))

@app.get("/api/patients")
def get_all_patients(db: Session = Depends(get_db)):
    patients = db.query(models.Patient).all()
    return patients

@app.get("/api/patients/{patient_id}")
def get_patient(patient_id: str, db: Session = Depends(get_db)):
    patient = db.query(models.Patient).filter(models.Patient.patient_id == UUID(patient_id)).first()
    if not patient:
         raise HTTPException(status_code=404, detail="Patient not found")
    
    consultations = db.query(models.Consultation).filter(models.Consultation.patient_id == UUID(patient_id)).all()
    
    return {
        "patient": patient,
        "consultations": consultations
    }

@app.get("/api/doctors")
def get_all_doctors(db: Session = Depends(get_db)):
    doctors = db.query(models.Doctor).all()
    return doctors

@app.get("/api/laboratory")
def get_laboratory_dashboard(db: Session = Depends(get_db)):
    tests = db.query(models.DiagnosticTest).all()
    result = []
    for t in tests:
        c = db.query(models.Consultation).filter(models.Consultation.consultation_id == t.consultation_id).first()
        result.append({
            "test_id": str(t.test_id),
            "patient_id": str(c.patient_id) if c else "Unknown",
            "test_name": t.test_name,
            "status": t.status
        })
    return result

@app.get("/api/pharmacy")
def get_pharmacy_dashboard(db: Session = Depends(get_db)):
    prescriptions = db.query(models.Prescription).all()
    result = []
    for p in prescriptions:
        c = db.query(models.Consultation).filter(models.Consultation.consultation_id == p.consultation_id).first()
        result.append({
            "prescription_id": str(p.prescription_id),
            "patient_id": str(c.patient_id) if c else "Unknown",
            "medicine_name": p.medicine_name,
            "dosage": p.dosage,
            "frequency": p.frequency,
            "duration": p.duration
        })
    return result
