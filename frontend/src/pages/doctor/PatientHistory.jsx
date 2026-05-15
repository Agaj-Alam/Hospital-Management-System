import { useState } from 'react';
import { doctorAPI } from '../../api/endpoints';
import LoadingSpinner from '../../components/LoadingSpinner';

const PatientHistory = () => {
  const [patientId, setPatientId] = useState('');
  const [history, setHistory] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSearch = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await doctorAPI.getPatientHistory(patientId);
      setHistory(res.data);
    } catch { setHistory(null); }
    setLoading(false);
  };

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Patient History</h1>
      <form onSubmit={handleSearch} className="card flex gap-4">
        <input type="number" required value={patientId} onChange={e => setPatientId(e.target.value)}
          className="input-field flex-1" placeholder="Enter Patient ID" />
        <button type="submit" className="btn-primary">Search</button>
      </form>

      {loading ? <LoadingSpinner /> : (
        history && (
          <div className="space-y-8">
            <div>
              <h2 className="text-xl font-bold text-gray-700 mb-4 border-b pb-2">Appointment History</h2>
              {history.appointments?.length > 0 ? (
                <div className="space-y-3">
                  {history.appointments.map(apt => (
                    <div key={apt.id} className="card">
                      <div className="flex justify-between items-start">
                        <div>
                          <h3 className="font-semibold text-gray-800">Dr. {apt.doctorName}</h3>
                          <p className="text-sm text-gray-500">{apt.doctorSpecialization}</p>
                        </div>
                        <span className={`px-2 py-0.5 text-xs rounded-full ${apt.status === 'COMPLETED' ? 'bg-emerald-100 text-emerald-700' : 'bg-gray-100 text-gray-700'}`}>
                          {apt.status}
                        </span>
                      </div>
                      <p className="text-sm text-gray-600 mt-2">📅 {apt.appointmentDate} at {apt.appointmentTime}</p>
                      {apt.reason && <p className="text-sm text-gray-500 mt-1">Reason: {apt.reason}</p>}
                    </div>
                  ))}
                </div>
              ) : <p className="text-gray-500">No past appointments found.</p>}
            </div>

            <div>
              <h2 className="text-xl font-bold text-gray-700 mb-4 border-b pb-2">Prescription History</h2>
              {history.prescriptions?.length > 0 ? (
                <div className="space-y-3">
                  {history.prescriptions.map(p => (
                    <div key={p.id} className="card">
                      <h3 className="font-semibold text-gray-800">{p.medication}</h3>
                      <p className="text-sm text-gray-500">Dosage: {p.dosage} | Duration: {p.duration}</p>
                      <p className="text-sm text-gray-400">Date: {p.prescriptionDate}</p>
                      {p.instructions && <p className="text-sm text-gray-600 mt-2 bg-gray-50 p-3 rounded-lg">{p.instructions}</p>}
                    </div>
                  ))}
                </div>
              ) : <p className="text-gray-500">No past prescriptions found.</p>}
            </div>
          </div>
        )
      )}
    </div>
  );
};

export default PatientHistory;
