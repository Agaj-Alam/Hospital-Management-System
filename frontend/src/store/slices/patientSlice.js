import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { adminAPI } from '../../api/endpoints';

export const fetchPatients = createAsyncThunk('patients/fetchAll', async (_, { rejectWithValue }) => {
  try { return (await adminAPI.getPatients()).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const togglePatientStatus = createAsyncThunk('patients/toggleStatus', async (id, { rejectWithValue }) => {
  try { await adminAPI.togglePatientStatus(id); return id; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

const patientSlice = createSlice({
  name: 'patients',
  initialState: { list: [], loading: false, error: null },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchPatients.pending, (state) => { state.loading = true; })
      .addCase(fetchPatients.fulfilled, (state, action) => { state.loading = false; state.list = action.payload; })
      .addCase(fetchPatients.rejected, (state, action) => { state.loading = false; state.error = action.payload; })
      .addCase(togglePatientStatus.fulfilled, (state, action) => {
        const p = state.list.find(p => p.id === action.payload);
        if (p) p.active = !p.active;
      });
  },
});

export default patientSlice.reducer;
