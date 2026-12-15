import { BrowserRouter as Router, Routes, Route, Link } from "react-router-dom";
import PatientConsultation from "./pages/PatientConsultation";
import ConsultationSummary from "./pages/ConsultationSummary";
import PatientRecord from "./pages/PatientRecord";
import LaboratoryDashboard from "./pages/LaboratoryDashboard";
import { Mic, FileText, Beaker } from "lucide-react";
import "./App.css";

function App() {
  return (
    <Router>
      <div className="min-h-screen bg-gray-50 dark:bg-gray-900 text-gray-900 dark:text-gray-100 font-sans transition-colors duration-300">
        
        {/* Navigation Bar */}
        <nav className="bg-white dark:bg-gray-800 shadow-md border-b border-gray-100 dark:border-gray-700 sticky top-0 z-50">
          <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
            <div className="flex justify-between h-16">
              <div className="flex items-center gap-3">
                 <div className="bg-indigo-600 p-2 rounded-xl text-white shadow-sm">
                     <Mic size={24} />
                 </div>
                 <span className="font-extrabold text-2xl tracking-tight text-indigo-900 dark:text-gray-100">
                     MedAssist <span className="text-indigo-600 dark:text-indigo-400">AI</span>
                 </span>
              </div>
              <div className="flex items-center space-x-2 sm:space-x-6">
                <Link to="/" className="px-3 py-2 rounded-lg text-sm font-semibold text-gray-700 dark:text-gray-300 hover:text-indigo-600 dark:hover:text-indigo-400 hover:bg-indigo-50 dark:hover:bg-gray-700 transition-all flex items-center gap-2">
                    <Mic size={18} className="hidden sm:block" /> Consult
                </Link>
                <Link to="/record" className="px-3 py-2 rounded-lg text-sm font-semibold text-gray-700 dark:text-gray-300 hover:text-indigo-600 dark:hover:text-indigo-400 hover:bg-indigo-50 dark:hover:bg-gray-700 transition-all flex items-center gap-2">
                    <FileText size={18} className="hidden sm:block" /> Records
                </Link>
                <Link to="/laboratory" className="px-3 py-2 rounded-lg text-sm font-semibold text-gray-700 dark:text-gray-300 hover:text-indigo-600 dark:hover:text-indigo-400 hover:bg-indigo-50 dark:hover:bg-gray-700 transition-all flex items-center gap-2">
                    <Beaker size={18} className="hidden sm:block" /> Lab
                </Link>
              </div>
            </div>
          </div>
        </nav>

        {/* Main Content Area */}
        <main className="py-8 px-4 sm:px-6 lg:px-8 max-w-7xl mx-auto">
          <Routes>
            <Route path="/" element={<PatientConsultation />} />
            <Route path="/summary/:id" element={<ConsultationSummary />} />
            <Route path="/record" element={<PatientRecord />} />
            <Route path="/laboratory" element={<LaboratoryDashboard />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
