import { useEffect, useState } from 'react';
import { patientAPI } from '../../api/endpoints';
import LoadingSpinner from '../../components/LoadingSpinner';

const MedicalRecords = () => {
  const [prescriptions, setPrescriptions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    patientAPI.getPrescriptions().then(res => { setPrescriptions(res.data); setLoading(false); }).catch(() => setLoading(false));
  }, []);

  if (loading) return <LoadingSpinner />;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-800">Medical Records</h1>
      {prescriptions.length === 0 ? (
        <div className="card text-center py-12 text-gray-400">No prescriptions yet</div>
      ) : (
        <div className="space-y-3">
          {prescriptions.map(p => (
            <div key={p.id} className="card">
              <div className="flex justify-between items-start mb-3">
                <div>
                  <h3 className="font-semibold text-gray-800">{p.medication}</h3>
                  <p className="text-sm text-gray-500">By Dr. {p.doctorName}</p>
                </div>
                <span className="text-sm text-gray-400">{p.prescriptionDate}</span>
              </div>
              <div className="grid grid-cols-2 gap-3 text-sm">
                <div><span className="text-gray-500">Dosage:</span> <span className="font-medium">{p.dosage}</span></div>
                <div><span className="text-gray-500">Duration:</span> <span className="font-medium">{p.duration}</span></div>
              </div>
              {p.instructions && <p className="text-sm text-gray-600 mt-2 bg-gray-50 p-3 rounded-lg">{p.instructions}</p>}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MedicalRecords;
