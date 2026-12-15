import { useState, useEffect } from "react";
import axios from "axios";
import { Beaker, CheckCircle, Clock } from "lucide-react";

export default function LaboratoryDashboard() {
    const [tests, setTests] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchTests = async () => {
             try {
                 const response = await axios.get("http://127.0.0.1:8000/api/laboratory");
                 setTests(response.data);
             } catch (error) {
                 console.error("Failed to fetch lab tests", error);
             } finally {
                 setLoading(false);
             }
        };

        fetchTests();
        // Set up polling for real-time feel
        const interval = setInterval(fetchTests, 5000);
        return () => clearInterval(interval);
    }, []);

    if (loading) return <div className="p-8 text-center text-gray-500 animate-pulse">Loading Lab Dashboard...</div>;

    return (
        <div className="max-w-6xl mx-auto p-4 sm:p-6 lg:p-8 animate-fade-in-up">
            <div className="bg-white dark:bg-gray-800 rounded-3xl shadow-xl border border-gray-100 dark:border-gray-700 overflow-hidden">
                <div className="p-8 bg-gradient-to-r from-teal-600 to-emerald-600 text-white flex items-center gap-4">
                    <div className="bg-white/20 p-3 rounded-2xl backdrop-blur-sm shadow-inner">
                        <Beaker size={32} />
                    </div>
                    <div>
                        <h1 className="text-3xl font-extrabold tracking-tight">Laboratory Dashboard</h1>
                        <p className="text-teal-100 font-medium mt-1">Real-time Diagnostics Queue</p>
                    </div>
                </div>

                <div className="p-0 sm:p-4">
                    <div className="overflow-x-auto">
                        <table className="w-full text-left border-collapse">
                            <thead>
                                <tr className="bg-gray-50 dark:bg-gray-900/50 text-gray-600 dark:text-gray-400 text-sm uppercase tracking-wider">
                                    <th className="p-4 font-semibold rounded-tl-xl">Patient ID</th>
                                    <th className="p-4 font-semibold">Test Name</th>
                                    <th className="p-4 font-semibold rounded-tr-xl">Status</th>
                                </tr>
                            </thead>
                            <tbody className="divide-y divide-gray-100 dark:divide-gray-700/50 text-gray-800 dark:text-gray-200">
                                {tests.length === 0 ? (
                                    <tr>
                                        <td colSpan="3" className="p-8 text-center text-gray-500 italic">No tests currently in queue.</td>
                                    </tr>
                                ) : (
                                    tests.map((test, idx) => (
                                        <tr key={idx} className="hover:bg-gray-50 dark:hover:bg-gray-700/30 transition-colors">
                                            <td className="p-4">
                                                <span className="bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300 px-3 py-1 rounded-full text-sm font-mono">
                                                    {test.patient_id.substring(0,8)}...
                                                </span>
                                            </td>
                                            <td className="p-4 font-medium text-gray-900 dark:text-white">
                                                {test.test_name}
                                            </td>
                                            <td className="p-4">
                                                <span className={`inline-flex items-center gap-2 px-3 py-1 rounded-full text-sm font-semibold shadow-sm ${
                                                    test.status === 'Pending' 
                                                    ? 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/40 dark:text-yellow-400' 
                                                    : 'bg-green-100 text-green-800 dark:bg-green-900/40 dark:text-green-400'
                                                }`}>
                                                    {test.status === 'Pending' ? <Clock size={14} /> : <CheckCircle size={14} />}
                                                    {test.status}
                                                </span>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    );
}
