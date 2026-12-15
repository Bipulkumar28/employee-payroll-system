import uuid
from sqlalchemy import Column, String, Integer, Text, ForeignKey, TIMESTAMP, func
from sqlalchemy.dialects.postgresql import UUID
from backend.database import Base
from sqlalchemy.orm import relationship

class Patient(Base):
    __tablename__ = "patients"
    patient_id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String(100))
    age = Column(Integer)
    gender = Column(String(10))
    phone = Column(String(15))
    preferred_language = Column(String(20))
    created_at = Column(TIMESTAMP, server_default=func.now())

class Doctor(Base):
    __tablename__ = "doctors"
    doctor_id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    name = Column(String(100))
    department = Column(String(100))
    language = Column(String(20))

class Consultation(Base):
    __tablename__ = "consultations"
    consultation_id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    patient_id = Column(UUID(as_uuid=True), ForeignKey("patients.patient_id"))
    doctor_id = Column(UUID(as_uuid=True), ForeignKey("doctors.doctor_id"))
    transcript = Column(Text)
    summary = Column(Text)
    diagnosis = Column(Text)
    created_at = Column(TIMESTAMP, server_default=func.now())
    
    symptoms = relationship("Symptom", backref="consultation")
    prescriptions = relationship("Prescription", backref="consultation")
    diagnostic_tests = relationship("DiagnosticTest", backref="consultation")

class Symptom(Base):
    __tablename__ = "symptoms"
    symptom_id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    consultation_id = Column(UUID(as_uuid=True), ForeignKey("consultations.consultation_id"))
    symptom_name = Column(String(100))
    duration = Column(String(50))
    severity = Column(String(50))

class Prescription(Base):
    __tablename__ = "prescriptions"
    prescription_id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    consultation_id = Column(UUID(as_uuid=True), ForeignKey("consultations.consultation_id"))
    medicine_name = Column(String(100))
    dosage = Column(String(50))
    frequency = Column(String(50))
    duration = Column(String(50))

class DiagnosticTest(Base):
    __tablename__ = "diagnostic_tests"
    test_id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    consultation_id = Column(UUID(as_uuid=True), ForeignKey("consultations.consultation_id"))
    test_name = Column(String(100))
    status = Column(String(50), default="Pending")
    result = Column(Text)
