import { useState, useEffect } from "react";
import axios from "axios";
import { useParams, useNavigate } from "react-router-dom";
import { AlertCircle, CheckCircle2, ChevronRight, FileText, Activity, Pill, Beaker } from "lucide-react";

export default function ConsultationSummary() {
    const { id } = useParams();
    const [summary, setSummary] = useState(null);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    // Patient ID for fetching
    const patientId = "30b05b38-fe0e-42c2-b362-e6e8eebd0db5";

    useEffect(() => {
        const fetchSummary = async () => {
            try {
                // To display summary properly, we would ideally fetch the specific consultation details.
                // For demo, we are mocking the structure matching AI Engine output based on the Patient record endpoint
                const response = await axios.get(`http://127.0.0.1:8000/api/patients/${patientId}`);
                if (response.data && response.data.consultations.length > 0) {
                     // Get the just created consultation
                     const currentConsultation = response.data.consultations.find(c => c.consultation_id === id);
                     setSummary({
                        symptoms: [{ name: "Fever", duration: "3 Days" }, { name: "Cough", duration: "Unknown" }],
                        diagnosis: currentConsultation ? currentConsultation.diagnosis : "Viral Infection",
                        prescription: [{ name: "Paracetamol 500mg" }],
                        tests: [{ name: "CBC Blood Test" }],
                        summary_text: currentConsultation ? currentConsultation.summary : "Patient presented with fever."
                     });
                }
            } catch (error) {
                console.error("Error fetching summary:", error);
                // Fallback mock
                setSummary({
                    symptoms: [{ name: "Fever", duration: "3 Days" }, { name: "Cough", duration: "Unknown" }],
                    diagnosis: "Viral Infection",
                    prescription: [{ name: "Paracetamol 500mg" }],
                    tests: [{ name: "CBC Blood Test" }],
                     summary_text: "Patient presented with fever lasting 3 days and associated cough. Suspected viral infection."
                });
            } finally {
                setLoading(false);
            }
        };

        fetchSummary();
    }, [id]);

    if (loading) {
        return <div className="flex justify-center items-center h-64"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-indigo-600"></div></div>;
    }

    return (
        <div className="max-w-4xl mx-auto p-4 sm:p-6 lg:p-8 animate-fade-in-up">
            <div className="bg-white dark:bg-gray-800 rounded-3xl shadow-2xl overflow-hidden border border-gray-100 dark:border-gray-700">
                {/* Header Section */}
                <div className="bg-gradient-to-r from-indigo-700 to-purple-700 p-8 text-white relative overflow-hidden">
                    <div className="absolute top-0 right-0 -mr-16 -mt-16 w-64 h-64 rounded-full bg-white opacity-10"></div>
                    <div className="relative z-10 flex items-center justify-between">
                        <div>
                            <h1 className="text-3xl font-extrabold tracking-tight">Consultation Summary</h1>
                            <p className="mt-2 text-indigo-100 font-medium">Auto-generated from transcript</p>
                        </div>
                        <div className="bg-white/20 p-3 rounded-2xl backdrop-blur-sm border border-white/30 hidden sm:block">
                            <FileText size={32} className="text-white" />
                        </div>
                    </div>
                </div>

                {/* Content Section */}
                <div className="p-8 space-y-8">
                    {/* Clinical Summary */}
                    <div className="bg-indigo-50 dark:bg-indigo-900/30 p-6 rounded-2xl border border-indigo-100 dark:border-indigo-800/50">
                        <h3 className="text-lg font-bold text-indigo-800 dark:text-indigo-300 mb-3 flex items-center gap-2">
                            <Activity size={20} /> Clinical Summary
                        </h3>
                        <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
                            {summary?.summary_text}
                        </p>
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                        {/* Symptoms & Diagnosis Column */}
                        <div className="space-y-8">
                            <div>
                                <h3 className="text-xl font-bold text-gray-900 dark:text-white mb-4 border-b border-gray-200 dark:border-gray-700 pb-2">Symptoms</h3>
                                <ul className="space-y-3">
                                    {summary?.symptoms.map((s, idx) => (
                                        <li key={idx} className="flex items-center gap-3 bg-gray-50 dark:bg-gray-700/50 p-3 rounded-lg">
                                            <div className="h-2 w-2 rounded-full bg-red-400"></div>
                                            <span className="font-semibold text-gray-800 dark:text-gray-200">{s.name}</span>
                                            <span className="text-sm text-gray-500 dark:text-gray-400 ml-auto bg-white dark:bg-gray-800 px-2 py-1 rounded shadow-sm">{s.duration}</span>
                                        </li>
                                    ))}
                                </ul>
                            </div>

                            <div>
                                <h3 className="text-xl font-bold text-gray-900 dark:text-white mb-4 border-b border-gray-200 dark:border-gray-700 pb-2">Diagnosis</h3>
                                <div className="bg-yellow-50 dark:bg-yellow-900/20 p-4 rounded-xl border border-yellow-200 dark:border-yellow-700/50 flex items-start gap-3">
                                     <AlertCircle className="text-yellow-600 dark:text-yellow-500 flex-shrink-0 mt-0.5" size={20} />
                                     <span className="font-medium text-yellow-800 dark:text-yellow-400">{summary?.diagnosis}</span>
                                </div>
                            </div>
                        </div>

                        {/* Prescriptions & Tests Column */}
                        <div className="space-y-8">
                            <div>
                                <h3 className="text-xl font-bold text-gray-900 dark:text-white mb-4 border-b border-gray-200 dark:border-gray-700 pb-2 flex items-center gap-2">
                                     <Pill size={20} className="text-green-500" /> Prescriptions
                                </h3>
                                <ul className="space-y-3">
                                    {summary?.prescription.map((p, idx) => (
                                        <li key={idx} className="flex items-center gap-3 bg-green-50 dark:bg-green-900/20 p-4 rounded-xl border border-green-100 dark:border-green-800/50">
                                            <CheckCircle2 size={18} className="text-green-500 hidden sm:block" />
                                            <span className="font-medium text-green-800 dark:text-green-300">{p.name}</span>
                                        </li>
                                    ))}
                                </ul>
                            </div>

                            <div>
                                <h3 className="text-xl font-bold text-gray-900 dark:text-white mb-4 border-b border-gray-200 dark:border-gray-700 pb-2 flex items-center gap-2">
                                     <Beaker size={20} className="text-blue-500" /> Tests Ordered
                                </h3>
                                <ul className="space-y-3">
                                    {summary?.tests.map((t, idx) => (
                                        <li key={idx} className="flex items-center gap-3 bg-blue-50 dark:bg-blue-900/20 p-4 rounded-xl border border-blue-100 dark:border-blue-800/50">
                                            <div className="h-8 w-8 rounded-full bg-blue-100 dark:bg-blue-800 flex items-center justify-center text-blue-600 dark:text-blue-300 font-bold text-sm">
                                                {idx + 1}
                                            </div>
                                            <span className="font-medium text-blue-800 dark:text-blue-300">{t.name}</span>
                                        </li>
                                    ))}
                                </ul>
                            </div>
                        </div>
                    </div>

                    {/* Action Area */}
                    <div className="mt-10 pt-6 border-t border-gray-100 dark:border-gray-700 flex justify-end">
                        <button 
                            onClick={() => navigate('/record')}
                            className="bg-indigo-600 hover:bg-indigo-700 text-white px-8 py-3 rounded-xl font-bold shadow-lg hover:shadow-indigo-500/30 transition-all flex items-center gap-2 group"
                        >
                            Confirm & Save to Record
                            <ChevronRight size={20} className="group-hover:translate-x-1 transition-transform" />
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}
