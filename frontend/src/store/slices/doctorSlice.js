import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import { publicAPI, adminAPI } from '../../api/endpoints';

export const fetchDoctors = createAsyncThunk('doctors/fetchAll', async (params, { rejectWithValue, getState }) => {
  try {
    const role = getState().auth.user?.role;
    if (role === 'ROLE_ADMIN') {
      return (await adminAPI.getDoctors()).data;
    }
    return (await publicAPI.getDoctors(params)).data; 
  } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const addDoctor = createAsyncThunk('doctors/add', async (data, { rejectWithValue }) => {
  try { return (await adminAPI.addDoctor(data)).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const updateDoctor = createAsyncThunk('doctors/update', async ({ id, data }, { rejectWithValue }) => {
  try { return (await adminAPI.updateDoctor(id, data)).data; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const deleteDoctor = createAsyncThunk('doctors/delete', async (id, { rejectWithValue }) => {
  try { await adminAPI.deleteDoctor(id); return id; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

export const removeDoctor = createAsyncThunk('doctors/remove', async (id, { rejectWithValue }) => {
  try { await adminAPI.removeDoctor(id); return id; } catch (e) { return rejectWithValue(e.response?.data?.message); }
});

const doctorSlice = createSlice({
  name: 'doctors',
  initialState: { list: [], loading: false, error: null },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchDoctors.pending, (state) => { state.loading = true; })
      .addCase(fetchDoctors.fulfilled, (state, action) => { state.loading = false; state.list = action.payload; })
      .addCase(fetchDoctors.rejected, (state, action) => { state.loading = false; state.error = action.payload; })
      .addCase(addDoctor.fulfilled, (state, action) => { state.list.push(action.payload); })
      .addCase(updateDoctor.fulfilled, (state, action) => {
        const idx = state.list.findIndex(d => d.id === action.payload.id);
        if (idx !== -1) state.list[idx] = action.payload;
      })
      .addCase(deleteDoctor.fulfilled, (state, action) => {
        const doc = state.list.find(d => d.id === action.payload);
        if (doc) doc.active = false; // Soft delete updates status instead of removing
      })
      .addCase(removeDoctor.fulfilled, (state, action) => {
        state.list = state.list.filter(d => d.id !== action.payload);
      });
  },
});

export default doctorSlice.reducer;
