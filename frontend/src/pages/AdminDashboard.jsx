import { useEffect, useState } from 'react';
import { BarChart3, BellRing, Plus, Trash2 } from 'lucide-react';
import api from '../api/client';

export default function AdminDashboard() {
  const [ridership, setRidership] = useState(null);
  const [stations, setStations] = useState([]);
  const [fareRules, setFareRules] = useState([]);
  const [alerts, setAlerts] = useState([]);

  const [alertForm, setAlertForm] = useState({ lineName: 'Purple', severity: 'INFO', message: '' });
  const [stationForm, setStationForm] = useState({ stationCode: '', stationName: '', lineName: 'Purple', sequenceOrder: 9, interchange: false });
  const [fareForm, setFareForm] = useState({ minStations: 1, maxStations: 3, baseFareInr: 15, peakSurchargeInr: 5 });

  useEffect(() => {
    loadAll();
  }, []);

  const loadAll = () => {
    api.get('/admin/dashboard/ridership').then((res) => setRidership(res.data)).catch(() => {});
    api.get('/admin/stations').then((res) => setStations(res.data)).catch(() => {});
    api.get('/admin/fare-rules').then((res) => setFareRules(res.data)).catch(() => {});
    api.get('/admin/alerts/all').then((res) => setAlerts(res.data)).catch(() => {});
  };

  const publishAlert = async (e) => {
    e.preventDefault();
    await api.post('/admin/alerts', alertForm);
    setAlertForm({ ...alertForm, message: '' });
    loadAll();
  };

  const deactivateAlert = async (id) => {
    await api.patch(`/admin/alerts/${id}/deactivate`);
    loadAll();
  };

  const addStation = async (e) => {
    e.preventDefault();
    await api.post('/admin/stations', { ...stationForm, sequenceOrder: Number(stationForm.sequenceOrder) });
    setStationForm({ stationCode: '', stationName: '', lineName: 'Purple', sequenceOrder: 9, interchange: false });
    loadAll();
  };

  const deleteStation = async (id) => {
    await api.delete(`/admin/stations/${id}`);
    loadAll();
  };

  const addFareRule = async (e) => {
    e.preventDefault();
    await api.post('/admin/fare-rules', {
      minStations: Number(fareForm.minStations),
      maxStations: Number(fareForm.maxStations),
      baseFareInr: Number(fareForm.baseFareInr),
      peakSurchargeInr: Number(fareForm.peakSurchargeInr),
    });
    loadAll();
  };

  const deleteFareRule = async (id) => {
    await api.delete(`/admin/fare-rules/${id}`);
    loadAll();
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      {/* Ridership KPIs */}
      {ridership && (
        <div className="grid-3">
          <div className="stat-card">
            <div className="stat-label">Total Trips (QR + Smart Card)</div>
            <div className="stat-value">{ridership.totalTrips}</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
              QR: {ridership.totalQrTickets} | Smart Card: {ridership.totalSmartCardTrips}
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-label">Total Fare Revenue</div>
            <div className="stat-value">₹{ridership.totalRevenueInr}</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
              QR: ₹{ridership.totalQrRevenueInr} | Card: ₹{ridership.totalSmartCardRevenueInr}
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-label">Configured Stations</div>
            <div className="stat-value">{stations.length}</div>
            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
              Across Purple, Aqua &amp; Red Lines
            </div>
          </div>
        </div>
      )}

      <div className="grid-2">
        {/* Station Ridership Table */}
        <div className="card">
          <div className="card-title">
            <span style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <BarChart3 size={18} /> Station-Wise Ridership
            </span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Station</th>
                  <th>QR Trips</th>
                  <th>Smart Card</th>
                  <th>Total</th>
                </tr>
              </thead>
              <tbody>
                {ridership?.stationBreakdown?.length ? ridership.stationBreakdown.map((s) => (
                  <tr key={s.stationCode}>
                    <td><strong>{s.stationName}</strong> ({s.stationCode})</td>
                    <td>{s.qrTrips}</td>
                    <td>{s.smartCardTrips}</td>
                    <td><strong>{s.totalTrips}</strong></td>
                  </tr>
                )) : (
                  <tr><td colSpan="4" style={{ color: 'var(--text-muted)' }}>No trips recorded yet.</td></tr>
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Service Alert Broadcaster */}
        <div className="card">
          <div className="card-title">
            <span style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <BellRing size={18} /> Service Alert Broadcaster
            </span>
          </div>
          <form onSubmit={publishAlert} style={{ marginBottom: '1rem' }}>
            <div className="grid-2">
              <div className="form-group">
                <label>Metro Line</label>
                <select value={alertForm.lineName} onChange={(e) => setAlertForm({ ...alertForm, lineName: e.target.value })}>
                  <option value="Purple">Purple</option>
                  <option value="Aqua">Aqua</option>
                  <option value="Red">Red</option>
                </select>
              </div>
              <div className="form-group">
                <label>Severity</label>
                <select value={alertForm.severity} onChange={(e) => setAlertForm({ ...alertForm, severity: e.target.value })}>
                  <option value="INFO">INFO</option>
                  <option value="DELAY">DELAY</option>
                  <option value="SUSPENDED">SUSPENDED</option>
                </select>
              </div>
            </div>
            <div className="form-group">
              <label>Advisory Message</label>
              <input
                required
                value={alertForm.message}
                onChange={(e) => setAlertForm({ ...alertForm, message: e.target.value })}
                placeholder="Signal maintenance at Civil Court..."
              />
            </div>
            <button type="submit" className="btn btn-primary">Broadcast Alert</button>
          </form>

          <div className="table-wrap" style={{ maxHeight: 180, overflowY: 'auto' }}>
            <table>
              <thead>
                <tr>
                  <th>Line</th>
                  <th>Severity</th>
                  <th>Message</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {alerts.map((a) => (
                  <tr key={a.id}>
                    <td>{a.lineName}</td>
                    <td>{a.severity}</td>
                    <td>{a.message}</td>
                    <td>
                      {a.active ? (
                        <button className="btn btn-danger btn-sm" onClick={() => deactivateAlert(a.id)}>Deactivate</button>
                      ) : (
                        <span style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>Archived</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <div className="grid-2">
        {/* Station Manager */}
        <div className="card">
          <div className="card-title">Metro Stations</div>
          <form onSubmit={addStation} style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1rem' }}>
            <input style={{ flex: '1 1 100px' }} required placeholder="Code" value={stationForm.stationCode} onChange={(e) => setStationForm({ ...stationForm, stationCode: e.target.value })} />
            <input style={{ flex: '2 1 140px' }} required placeholder="Name" value={stationForm.stationName} onChange={(e) => setStationForm({ ...stationForm, stationName: e.target.value })} />
            <select style={{ flex: '1 1 100px' }} value={stationForm.lineName} onChange={(e) => setStationForm({ ...stationForm, lineName: e.target.value })}>
              <option value="Purple">Purple</option>
              <option value="Aqua">Aqua</option>
              <option value="Red">Red</option>
            </select>
            <input style={{ width: 70 }} type="number" min="1" value={stationForm.sequenceOrder} onChange={(e) => setStationForm({ ...stationForm, sequenceOrder: e.target.value })} />
            <button className="btn btn-primary btn-sm"><Plus size={14} /> Add</button>
          </form>

          <div className="table-wrap" style={{ maxHeight: 240, overflowY: 'auto' }}>
            <table>
              <thead>
                <tr><th>Line</th><th>Seq</th><th>Station</th><th></th></tr>
              </thead>
              <tbody>
                {stations.map((s) => (
                  <tr key={s.id}>
                    <td><span className={`badge badge-${s.lineName}`}>{s.lineName}</span></td>
                    <td>{s.sequenceOrder}</td>
                    <td>{s.stationName} ({s.stationCode})</td>
                    <td><button className="btn btn-danger btn-sm" onClick={() => deleteStation(s.id)}><Trash2 size={13} /></button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* Fare Slabs Manager */}
        <div className="card">
          <div className="card-title">Distance-Based Fare Slabs</div>
          <form onSubmit={addFareRule} style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1rem' }}>
            <input style={{ width: 80 }} type="number" min="0" placeholder="Min" value={fareForm.minStations} onChange={(e) => setFareForm({ ...fareForm, minStations: e.target.value })} />
            <input style={{ width: 80 }} type="number" min="1" placeholder="Max" value={fareForm.maxStations} onChange={(e) => setFareForm({ ...fareForm, maxStations: e.target.value })} />
            <input style={{ width: 90 }} type="number" min="5" placeholder="Base ₹" value={fareForm.baseFareInr} onChange={(e) => setFareForm({ ...fareForm, baseFareInr: e.target.value })} />
            <input style={{ width: 90 }} type="number" min="0" placeholder="Peak ₹" value={fareForm.peakSurchargeInr} onChange={(e) => setFareForm({ ...fareForm, peakSurchargeInr: e.target.value })} />
            <button className="btn btn-primary btn-sm"><Plus size={14} /> Add</button>
          </form>

          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Hops Range</th><th>Base Fare</th><th>Peak Surcharge</th><th></th></tr>
              </thead>
              <tbody>
                {fareRules.map((f) => (
                  <tr key={f.id}>
                    <td>{f.minStations} – {f.maxStations} stations</td>
                    <td>₹{f.baseFareInr}</td>
                    <td>₹{f.peakSurchargeInr}</td>
                    <td><button className="btn btn-danger btn-sm" onClick={() => deleteFareRule(f.id)}><Trash2 size={13} /></button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
