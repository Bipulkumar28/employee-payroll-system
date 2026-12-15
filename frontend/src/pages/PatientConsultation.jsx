import "regenerator-runtime/runtime";
import { useState, useEffect } from "react";
import { Mic, Square, Loader, CheckCircle, AlertCircle } from "lucide-react";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import SpeechRecognition, { useSpeechRecognition } from 'react-speech-recognition';

export default function PatientConsultation() {
  const [isProcessing, setIsProcessing] = useState(false);
  const [tempTranscript, setTempTranscript] = useState("");
  const [language, setLanguage] = useState("hi-IN"); // Support for local language
  const navigate = useNavigate();

  const {
    transcript: speechTranscript,
    listening,
    resetTranscript,
    browserSupportsSpeechRecognition,
    isMicrophoneAvailable
  } = useSpeechRecognition();

  // Mock patient and doctor for demo purposes
  const patientId = "30b05b38-fe0e-42c2-b362-e6e8eebd0db5"; 
  const doctorId = "cc8823f6-4a57-4148-be5d-fe3cd5cb14f1";

  // Sync speech transcript with controlled text area
  useEffect(() => {
    if (listening) {
        setTempTranscript(speechTranscript);
    }
  }, [speechTranscript, listening]);

  const toggleRecording = () => {
      if (!browserSupportsSpeechRecognition) {
          // Fallback simulation for browsers/users without mic access
          if (listening || isProcessing) return; // not simulating 'listening' state manually without complex state mapping
          setTempTranscript("Patient: मुझे 3 दिन से बुखार है\nDoctor: Any cough?");
          return;
      }
      
      if (isMicrophoneAvailable === false && !listening) {
          alert("Microphone is not available or blocked by your browser settings. Please allow access or type manually. Alternatively, click 'Simulate Transcript' for a demo.");
          // don't return, let library handle requesting
      }
      
      if (listening) {
          SpeechRecognition.stopListening();
      } else {
          resetTranscript();
          setTempTranscript("");
          SpeechRecognition.startListening({ continuous: true, language: language, interimResults: true });
      }
  };

  const handleProcessTranscript = async () => {
    setIsProcessing(true);
    if (listening) {
        SpeechRecognition.stopListening();
    }
    
    try {
        const response = await axios.post("http://127.0.0.1:8000/api/consultation/process", {
            patient_id: patientId,
            doctor_id: doctorId,
            transcript: tempTranscript
        });
        
        if (response.data.status === "Success") {
             navigate(`/summary/${response.data.consultation_id}`);
        }
    } catch (error) {
        console.error("Failed to process consultation", error);
        alert("Failed to process consultation. Please ensure Backend is running.");
    } finally {
        setIsProcessing(false);
    }
  };

  return (
    <div className="flex flex-col items-center justify-center min-h-[80vh] p-6 max-w-2xl mx-auto">
      <div className="w-full bg-white dark:bg-gray-800 rounded-2xl shadow-xl overflow-hidden animate-fade-in">
        <div className="p-6 bg-gradient-to-r from-blue-600 to-indigo-700 text-white flex justify-between items-center">
            <div>
                <h2 className="text-2xl font-bold tracking-tight">Consultation</h2>
                <p className="text-blue-100/80 text-sm mt-1">Live Multilingual Voice Capture</p>
            </div>
            <div className={`h-3 w-3 rounded-full ${listening ? 'bg-red-500 animate-pulse' : 'bg-green-500'}`}></div>
        </div>
        
        <div className="p-8">
            {!browserSupportsSpeechRecognition && (
                 <div className="mb-4 p-4 bg-yellow-50 text-yellow-800 rounded-xl flex items-start gap-3 border border-yellow-200">
                     <AlertCircle className="flex-shrink-0 mt-0.5" size={20} />
                     <p className="text-sm font-medium">Your browser does not support Web Speech API natively. 'Start Voice Capture' will load a simulated transcription instead. You can still type manually.</p>
                 </div>
            )}
            
            {browserSupportsSpeechRecognition && isMicrophoneAvailable === false && !listening && tempTranscript.length === 0 && (
                 <div className="mb-4 p-4 bg-orange-50 text-orange-800 rounded-xl flex items-start gap-3 border border-orange-200">
                     <AlertCircle className="flex-shrink-0 mt-0.5" size={20} />
                     <p className="text-sm font-medium">Microphone access is blocked. Please allow mic permissions in your browser address bar to use Voice Capture.</p>
                 </div>
            )}
        
            <div className="flex justify-end mb-4">
                <select 
                    value={language} 
                    onChange={(e) => setLanguage(e.target.value)}
                    className="p-3 rounded-lg border border-gray-300 dark:border-gray-600 bg-white dark:bg-gray-800 text-gray-700 dark:text-gray-200 font-medium focus:ring-2 focus:ring-indigo-500 shadow-sm"
                    disabled={isProcessing || listening}
                >
                    <option value="hi-IN">Hindi (Local Language)</option>
                    <option value="en-US">English</option>
                </select>
            </div>

            <textarea 
                className={`w-full min-h-[200px] mb-8 p-6 bg-gray-50 dark:bg-gray-900 rounded-xl border ${listening ? 'border-red-300 dark:border-red-800 ring-2 ring-red-100 dark:ring-red-900/30' : 'border-gray-200 dark:border-gray-700'} whitespace-pre-line text-lg font-medium text-gray-700 dark:text-gray-200 shadow-inner focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none resize-y transition-all`}
                placeholder={listening ? "Listening... Speak in Hindi or English." : "Type, paste, or click 'Start Voice Capture' to speak..."}
                value={tempTranscript}
                onChange={(e) => setTempTranscript(e.target.value)}
                disabled={isProcessing}
            />

            <div className="flex justify-center flex-wrap gap-4">
                {!isProcessing && (
                    <button 
                        onClick={toggleRecording}
                        className={`group relative flex items-center justify-center gap-3 px-8 py-4 rounded-full font-semibold text-lg transition-all duration-300 shadow-lg w-full sm:w-auto overflow-hidden text-center ${
                            listening 
                            ? 'bg-red-600 hover:bg-red-700 text-white hover:shadow-red-500/30 animate-pulse-slow' 
                            : 'bg-white hover:bg-gray-50 text-red-600 border-2 border-red-100 hover:border-red-200 dark:bg-gray-800 dark:text-red-400 dark:border-red-900/30 dark:hover:bg-gray-700'
                        }`}
                    >
                        {listening ? (
                            <>
                                <Square size={24} className="fill-current"/> Stop Listening
                            </>
                        ) : (
                            <>
                                <Mic size={24} className="group-hover:scale-110 transition-transform"/> Start Voice Capture
                            </>
                        )}
                    </button>
                )}

                {!isProcessing && (
                    <button 
                        onClick={handleProcessTranscript}
                        disabled={!tempTranscript.trim()}
                        className="group relative flex items-center justify-center gap-3 bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 disabled:cursor-not-allowed text-white px-8 py-4 rounded-full font-semibold text-lg transition-all duration-300 shadow-lg hover:shadow-blue-500/30 w-full sm:w-auto overflow-hidden text-center"
                    >
                        <CheckCircle size={24} className="group-hover:scale-110 transition-transform"/>
                        Process Consultation
                    </button>
                )}

                {/* Developer / Fallback tool to let users test the flow without a working microphone natively */}
                {!isProcessing && (
                    <button 
                        onClick={() => setTempTranscript("Doctor: Hello, how can I help you today?\nPatient: I've been having a severe headache for the past two days.\nDoctor: Does it hurt behind your eyes?\nPatient: Yes, especially behind the left eye.")}
                        className="group relative flex items-center justify-center gap-3 bg-gray-600 hover:bg-gray-700 text-white px-8 py-4 rounded-full font-semibold text-lg transition-all duration-300 shadow-lg hover:shadow-gray-500/30 w-full sm:w-auto overflow-hidden text-center mt-4 sm:mt-0"
                    >
                        Simulate Transcript
                    </button>
                )}

                {isProcessing && (
                     <div className="flex flex-col items-center gap-4 text-blue-600 font-medium">
                         <Loader size={40} className="animate-spin" />
                         <p>AI Clinical Engine Processing Transcript...</p>
                     </div>
                )}
            </div>
            
            <div className="mt-8 p-4 bg-gray-100 dark:bg-gray-800 rounded-lg text-xs font-mono text-gray-500 overflow-x-auto">
                <p className="font-bold mb-2">Debug Info (Please share these values if it still fails):</p>
                <ul className="space-y-1">
                    <li>browserSupportsSpeechRecognition: {String(browserSupportsSpeechRecognition)}</li>
                    <li>isMicrophoneAvailable: {String(isMicrophoneAvailable)}</li>
                    <li>listening: {String(listening)}</li>
                    <li>has window.SpeechRecognition: {String(typeof window !== 'undefined' && !!window.SpeechRecognition)}</li>
                    <li>has window.webkitSpeechRecognition: {String(typeof window !== 'undefined' && !!window.webkitSpeechRecognition)}</li>
                    <li>protocol: {typeof window !== 'undefined' ? window.location.protocol : 'unknown'}</li>
                </ul>
            </div>
        </div>
      </div>
    </div>
  );
}
