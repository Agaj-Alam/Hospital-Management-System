import { useState } from 'react';
import { doctorAPI } from '../../api/endpoints';
import toast from 'react-hot-toast';

const AddPrescription = () => {
  const [form, setForm] = useState({ appointmentId: '', medication: '', dosage: '', duration: '', instructions: '' });

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await doctorAPI.addPrescription({ ...form, appointmentId: Number(form.appointmentId) });
      toast.success('Prescription added!');
      setForm({ appointmentId: '', medication: '', dosage: '', duration: '', instructions: '' });
    } catch { toast.error('Failed to add prescription'); }
  };

  return (
    <div className="space-y-6 max-w-2xl">
      <h1 className="text-2xl font-bold text-gray-800">Add Prescription</h1>
      <form onSubmit={handleSubmit} className="card space-y-4">
        <div>
          <label className="block text-sm font-medium text-gray-600 mb-1">Appointment ID</label>
          <input type="number" required value={form.appointmentId}
            onChange={e => setForm({ ...form, appointmentId: e.target.value })} className="input-field"
            placeholder="Enter appointment ID" />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-600 mb-1">Medication</label>
          <input type="text" required value={form.medication}
            onChange={e => setForm({ ...form, medication: e.target.value })} className="input-field" />
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-600 mb-1">Dosage</label>
            <input type="text" required value={form.dosage}
              onChange={e => setForm({ ...form, dosage: e.target.value })} className="input-field" placeholder="e.g., 500mg twice daily" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-600 mb-1">Duration</label>
            <input type="text" value={form.duration}
              onChange={e => setForm({ ...form, duration: e.target.value })} className="input-field" placeholder="e.g., 7 days" />
          </div>
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-600 mb-1">Instructions</label>
          <textarea value={form.instructions} onChange={e => setForm({ ...form, instructions: e.target.value })}
            className="input-field" rows="3" placeholder="Take after meals..." />
        </div>
        <button type="submit" className="btn-primary">Add Prescription</button>
      </form>
    </div>
  );
};

export default AddPrescription;
