from pydantic import BaseModel
from typing import List, Optional
from uuid import UUID

class SymptomCreate(BaseModel):
    symptom: str
    duration: str
    severity: str

class PrescriptionCreate(BaseModel):
    medicine_name: str
    dosage: str
    frequency: str
    duration: str
    instructions: str

class DiagnosticTestCreate(BaseModel):
    test_name: str
    reason: str

class PharmacyWorkflow(BaseModel):
    medications_to_dispense: List[str]

class LaboratoryWorkflow(BaseModel):
    tests_requested: List[str]

class DepartmentWorkflow(BaseModel):
    pharmacy: PharmacyWorkflow
    laboratory: LaboratoryWorkflow

class FollowUp(BaseModel):
    recommended_after_days: str
    instructions: str

class StructuredMedicalRecord(BaseModel):
    patient_id: str
    consultation_summary: str
    detected_language: str
    translated_consultation: str
    symptoms: List[SymptomCreate]
    medical_history: List[str]
    allergies: List[str]
    current_medications: List[str]
    suspected_conditions: List[str]
    prescription: List[PrescriptionCreate]
    diagnostic_tests: List[DiagnosticTestCreate]
    department_workflow: DepartmentWorkflow
    follow_up: FollowUp

class ConsultationRequest(BaseModel):
    patient_id: str
    doctor_id: str
    transcript: str

class RecordResponse(BaseModel):
    consultation_id: str
    status: str
