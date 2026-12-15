import json
import re
from typing import Dict, List, Any
from backend.schemas import StructuredMedicalRecord

def process_consultation(transcript: str) -> StructuredMedicalRecord:
    """ Mock AI processing of the transcript """
    
    t_lower = transcript.lower()
    
    symptoms_list: List[Dict[str, Any]] = []
    suspected_conds: List[str] = []
    prescriptions: List[Dict[str, Any]] = []
    tests: List[Dict[str, Any]] = []
    
    # Try to extract duration dynamically using regex
    # Matches "3 days", "2 weeks", "4 months", "3 दिन", etc.
    duration_match = re.search(r'(\d+)\s*(day|days|week|weeks|month|months|दिन|हफ्ते|महीने)', t_lower)
    extracted_duration = "Unknown / Recent"
    if duration_match:
        extracted_duration = duration_match.group(0).title() # e.g. "3 Days"
        
    # Dictionary of conditions and multiple dynamic triggers
    conditions_db: List[Dict[str, Any]] = [
        {
            "triggers": ["fever", "बुखार", "temperature", "hot"],
            "symptom": {"symptom": "Fever", "severity": "Moderate"},
            "condition": "Viral Infection",
            "prescription": {"medicine_name": "Paracetamol", "dosage": "500mg", "frequency": "Twice a day", "duration": "5 days", "instructions": "Take after meals"},
            "test": {"test_name": "CBC Blood Test", "reason": "Check for infection markers"}
        },
        {
            "triggers": ["cough", "खासी", "khasi", "cold", "जुकाम"],
            "symptom": {"symptom": "Cough/Cold", "severity": "Mild"},
            "condition": "Upper Respiratory Tract Infection",
            "prescription": {"medicine_name": "Cough Syrup", "dosage": "10ml", "frequency": "Three times a day", "duration": "5 days", "instructions": "Take with warm water"},
            "test": None
        },
        {
            "triggers": ["pain", "दर्द", "dard", "headache", "bodyache", "hurt", "sir dard"],
            "symptom": {"symptom": "Pain/Ache", "severity": "Moderate"},
            "condition": "General Body Ache / Myalgia",
            "prescription": {"medicine_name": "Ibuprofen", "dosage": "400mg", "frequency": "As needed", "duration": "3 days", "instructions": "After food"},
            "test": None
        },
        {
            "triggers": ["stomach", "पेट", "pet", "acidity", "gas", "vomiting", "nausea", "loose motion", "दस्त"],
            "symptom": {"symptom": "Gastrointestinal Distress", "severity": "Moderate"},
            "condition": "Gastritis / Food Poisoning",
            "prescription": {"medicine_name": "Pantoprazole", "dosage": "40mg", "frequency": "Once a day", "duration": "5 days", "instructions": "Empty stomach in morning"},
            "test": {"test_name": "Stool Routine", "reason": "Check for GI infection"}
        },
        {
            "triggers": ["sugar", "diabetes", "diabetic", "urine", "thirsty"],
            "symptom": {"symptom": "Polyuria / High Blood Sugar", "severity": "High"},
            "condition": "Uncontrolled Diabetes Mellitus",
            "prescription": {"medicine_name": "Metformin", "dosage": "500mg", "frequency": "Twice a day", "duration": "30 days", "instructions": "With meals"},
            "test": {"test_name": "HbA1c & Fasting Glucose", "reason": "Monitor long-term blood sugar levels"}
        },
        {
            "triggers": ["pressure", "hypertension", "bp", "dizziness", "चक्कर", "hypertension"],
            "symptom": {"symptom": "Dizziness / High BP", "severity": "High"},
            "condition": "Hypertension",
            "prescription": {"medicine_name": "Amlodipine", "dosage": "5mg", "frequency": "Once a day", "duration": "30 days", "instructions": "Morning after breakfast"},
            "test": {"test_name": "ECG", "reason": "Check heart rhythm and function"}
        },
        {
            "triggers": ["allergy", "rash", "खुजली", "itching", "skin"],
            "symptom": {"symptom": "Skin Rash / Itching", "severity": "Mild"},
            "condition": "Allergic Dermatitis",
            "prescription": {"medicine_name": "Cetirizine", "dosage": "10mg", "frequency": "Once a day", "duration": "5 days", "instructions": "At night to avoid drowsiness"},
            "test": None
        }
    ]
    
    for cond in conditions_db:
        # Check if any of the triggers for this condition exist in the transcript transcript
        if any(trigger in t_lower for trigger in cond["triggers"]):
            # Add symptom
            symp_data = cond.get("symptom", {})
            symp = {"symptom": symp_data.get("symptom", ""), "severity": symp_data.get("severity", ""), "duration": extracted_duration}
            symptoms_list.append(symp)
            
            # Add suspected condition
            cond_name = cond.get("condition", "")
            if cond_name and cond_name not in suspected_conds:
                suspected_conds.append(cond_name)
                
            # Add prescription
            prescrip = cond.get("prescription")
            if prescrip:
                prescriptions.append(prescrip)
            
            # Add tests if any
            test_data = cond.get("test")
            if test_data:
                # Avoid duplicate tests
                if not any(t.get("test_name") == test_data.get("test_name") for t in tests):
                    tests.append(test_data)

    # Default fallback if absolutely nothing matches
    if not symptoms_list:
        symptoms_list.append({"symptom": "General Checkup", "duration": "N/A", "severity": "Low"})
        suspected_conds.append("Routine Observation / Healthy")
        prescriptions.append({
            "medicine_name": "Multivitamin Supplements", "dosage": "1 tablet",
            "frequency": "Daily", "duration": "30 days", "instructions": "After breakfast"
        })
        
    # Mock English translation of the transcript based on known keywords
    translated_stmt = transcript
    if "auto-detected" or "hi-IN" in transcript.lower():
         translation_dict = {
             "मुझे 3 दिन से बुखार है": "I have been having fever for 3 days",
             "बुखार": "fever",
             "खासी": "cough",
             "जुकाम": "cold",
             "दर्द": "pain",
             "पेट": "stomach",
             "दस्त": "loose motion",
             "चक्कर": "dizziness",
             "खुजली": "itching"
         }
         
         # simple greedy replace for mock
         for hi, en in translation_dict.items():
            translated_stmt = translated_stmt.replace(hi, en)

    mock_response = {
        "patient_id": "WILL-BE-REPLACED",
        "consultation_summary": f"Patient consultation processed. Detected {len(symptoms_list)} specific symptom(s) and assigned appropriate treatment plan.",
        "detected_language": "Hindi (Auto-translated to English)" if translated_stmt != transcript else "English",
        "translated_consultation": translated_stmt if translated_stmt.strip() else "[No Transcript Provided]",
        "symptoms": symptoms_list,
        "medical_history": [],
        "allergies": [],
        "current_medications": [],
        "suspected_conditions": suspected_conds,
        "prescription": prescriptions,
        "diagnostic_tests": tests,
        "department_workflow": {
            "pharmacy": {
                "medications_to_dispense": [p.get('medicine_name', '') for p in prescriptions]
            },
            "laboratory": {
                "tests_requested": [t.get('test_name', '') for t in tests]
            }
        },
        "follow_up": {
            "recommended_after_days": "7",
            "instructions": "Return if symptoms persist or worsen."
        }
    }
    
    return StructuredMedicalRecord(**mock_response)
