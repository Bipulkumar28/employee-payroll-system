import { useState, useEffect } from "react";
import axios from "axios";
import { User, Calendar, FileText, Activity, Beaker, Pill } from "lucide-react";

export default function PatientRecord() {
    const [patientData, setPatientData] = useState(null);
    const patientId = "30b05b38-fe0e-42c2-b362-e6e8eebd0db5";

    useEffect(() => {
        axios.get(`http://127.0.0.1:8000/api/patients/${patientId}`)
            .then(res => setPatientData(res.data))
            .catch(err => console.error("Error fetching patient", err));
    }, [patientId]);

    if (!patientData) return <div className="p-8 mt-10 text-center text-gray-500 animate-pulse">Loading Patient Data...</div>;

    const { patient, consultations } = patientData;

    return (
        <div className="max-w-5xl mx-auto p-4 sm:p-6 lg:p-8 animate-fade-in">
            {/* Patient Header Card */}
            <div className="bg-white dark:bg-gray-800 rounded-3xl shadow-xl p-8 mb-8 flex flex-col md:flex-row items-center gap-6 border border-gray-100 dark:border-gray-700">
                <div className="h-24 w-24 bg-indigo-100 dark:bg-indigo-900 rounded-full flex items-center justify-center text-indigo-600 dark:text-indigo-300 shadow-inner">
                     <User size={48} />
                </div>
                <div className="text-center md:text-left flex-1">
                    <h1 className="text-3xl font-extrabold text-gray-900 dark:text-white">{patient.name}</h1>
                    <div className="mt-2 flex flex-wrap justify-center md:justify-start gap-4 text-sm font-medium text-gray-500 dark:text-gray-400">
                        <span className="bg-gray-100 dark:bg-gray-700 px-3 py-1 rounded-full">ID: {patient.patient_id.substring(0,8)}...</span>
                        <span className="bg-gray-100 dark:bg-gray-700 px-3 py-1 rounded-full">{patient.age} yrs • {patient.gender}</span>
                        <span className="bg-gray-100 dark:bg-gray-700 px-3 py-1 rounded-full">Lang: {patient.preferred_language}</span>
                    </div>
                </div>
            </div>

            <h2 className="text-2xl font-bold text-gray-900 dark:text-white mb-6 flex items-center gap-2">
                <Calendar className="text-indigo-500"/> Consultation History
            </h2>

            <div className="space-y-6">
                {consultations.length === 0 ? (
                    <div className="text-center p-12 bg-white dark:bg-gray-800 rounded-3xl border border-dashed border-gray-300 dark:border-gray-600 text-gray-500">
                        No consultations found.
                    </div>
                ) : (
                    consultations.map((c, idx) => (
                        <div key={idx} className="bg-white dark:bg-gray-800 rounded-2xl shadow-md border border-gray-100 dark:border-gray-700 overflow-hidden hover:shadow-lg transition-shadow duration-300">
                             <div className="bg-gray-50 dark:bg-gray-900/50 p-4 border-b border-gray-100 dark:border-gray-700 flex justify-between items-center cursor-pointer hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors">
                                 <div className="flex items-center gap-3">
                                     <div className="bg-indigo-100 dark:bg-indigo-900/50 p-2 rounded-lg text-indigo-600 dark:text-indigo-400">
                                         <FileText size={20} />
                                     </div>
                                     <span className="font-semibold text-gray-800 dark:text-gray-200">
                                         {new Date(c.created_at).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric'})}
                                     </span>
                                 </div>
                                 <span className="text-sm px-3 py-1 rounded-full bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400 font-medium">
                                     Completed
                                 </span>
                             </div>
                             
                             <div className="p-6 grid grid-cols-1 md:grid-cols-3 gap-6">
                                 <div className="space-y-4">
                                     <h4 className="flex items-center gap-2 font-bold text-gray-700 dark:text-gray-300 text-sm uppercase tracking-wider">
                                        <Activity size={16} className="text-blue-500" /> Diagnosis
                                     </h4>
                                     <p className="text-gray-900 dark:text-white font-medium bg-blue-50 dark:bg-blue-900/20 p-3 rounded-xl border border-blue-100 dark:border-blue-800/50">
                                         {c.diagnosis || "No specific diagnosis recorded"}
                                     </p>
                                 </div>
                                 <div className="space-y-4 md:col-span-2">
                                     <h4 className="flex items-center gap-2 font-bold text-gray-700 dark:text-gray-300 text-sm uppercase tracking-wider">
                                         <FileText size={16} className="text-gray-400" /> Summary
                                     </h4>
                                     <p className="text-gray-600 dark:text-gray-400 leading-relaxed text-sm">
                                         {c.summary || "No summary provided."}
                                     </p>
                                 </div>
                             </div>
                        </div>
                    ))
                )}
            </div>
        </div>
    );
}
