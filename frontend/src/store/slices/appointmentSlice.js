import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { patientAPI, doctorAPI, adminAPI } from '../../api/endpoints';

export const fetchPatientAppointments = createAsyncThunk('appointments/fetchPatient', async (_, { rejectWithValue }) => {
  try { return (await patientAPI.getAppointments()).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const fetchDoctorAppointments = createAsyncThunk('appointments/fetchDoctor', async (_, { rejectWithValue }) => {
  try { return (await doctorAPI.getAppointments()).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const fetchAllAppointments = createAsyncThunk('appointments/fetchAll', async (_, { rejectWithValue }) => {
  try { return (await adminAPI.getAppointments()).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const bookAppointment = createAsyncThunk('appointments/book', async (data, { rejectWithValue }) => {
  try { return (await patientAPI.bookAppointment(data)).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const cancelAppointment = createAsyncThunk('appointments/cancel', async (id, { rejectWithValue }) => {
  try { return (await patientAPI.cancelAppointment(id)).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const updateAppointmentStatus = createAsyncThunk('appointments/updateStatus', async ({ id, data }, { rejectWithValue }) => {
  try { return (await doctorAPI.updateAppointmentStatus(id, data)).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

const appointmentSlice = createSlice({
  name: 'appointments',
  initialState: { list: [], loading: false, error: null },
  reducers: { clearAppointmentError: (state) => { state.error = null; } },
  extraReducers: (builder) => {
    const handlePending = (state) => { state.loading = true; state.error = null; };
    const handleRejected = (state, action) => { state.loading = false; state.error = action.payload; };
    builder
      .addCase(fetchPatientAppointments.pending, handlePending)
      .addCase(fetchPatientAppointments.fulfilled, (state, action) => { state.loading = false; state.list = action.payload; })
      .addCase(fetchPatientAppointments.rejected, handleRejected)
      .addCase(fetchDoctorAppointments.pending, handlePending)
      .addCase(fetchDoctorAppointments.fulfilled, (state, action) => { state.loading = false; state.list = action.payload; })
      .addCase(fetchDoctorAppointments.rejected, handleRejected)
      .addCase(fetchAllAppointments.pending, handlePending)
      .addCase(fetchAllAppointments.fulfilled, (state, action) => { state.loading = false; state.list = action.payload; })
      .addCase(fetchAllAppointments.rejected, handleRejected)
      .addCase(bookAppointment.fulfilled, (state, action) => { state.list.unshift(action.payload); })
      .addCase(cancelAppointment.fulfilled, (state, action) => {
        const idx = state.list.findIndex(a => a.id === action.payload.id);
        if (idx !== -1) state.list[idx] = action.payload;
      })
      .addCase(updateAppointmentStatus.fulfilled, (state, action) => {
        const idx = state.list.findIndex(a => a.id === action.payload.id);
        if (idx !== -1) state.list[idx] = action.payload;
      });
  },
});

export const { clearAppointmentError } = appointmentSlice.actions;
export default appointmentSlice.reducer;
