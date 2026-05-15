import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { adminAPI, patientAPI } from '../../api/endpoints';

export const fetchAllPayments = createAsyncThunk('payments/fetchAll', async (_, { rejectWithValue }) => {
  try { return (await adminAPI.getPayments()).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const fetchPatientPayments = createAsyncThunk('payments/fetchPatient', async (_, { rejectWithValue }) => {
  try { return (await patientAPI.getPayments()).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

const paymentSlice = createSlice({
  name: 'payments',
  initialState: { list: [], loading: false, error: null },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchAllPayments.pending, (state) => { state.loading = true; })
      .addCase(fetchAllPayments.fulfilled, (state, action) => { state.loading = false; state.list = action.payload; })
      .addCase(fetchAllPayments.rejected, (state, action) => { state.loading = false; state.error = action.payload; })
      .addCase(fetchPatientPayments.pending, (state) => { state.loading = true; })
      .addCase(fetchPatientPayments.fulfilled, (state, action) => { state.loading = false; state.list = action.payload; })
      .addCase(fetchPatientPayments.rejected, (state, action) => { state.loading = false; state.error = action.payload; });
  },
});

export default paymentSlice.reducer;
