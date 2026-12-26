import { useEffect, useState } from 'react';
import { ScanLine, Users } from 'lucide-react';
import api from '../api/client';

export default function GateConsole() {
  const [stations, setStations] = useState([]);
  const [stationCode, setStationCode] = useState('PCMC');
  const [scanMode, setScanMode] = useState('QR_TICKET');
  const [direction, setDirection] = useState('ENTRY');
  const [tokenOrCardNumber, setTokenOrCardNumber] = useState('');
  const [result, setResult] = useState(null);
  const [errorMsg, setErrorMsg] = useState('');
  const [activeCommuters, setActiveCommuters] = useState([]);

  useEffect(() => {
    api.get('/metro/stations').then((res) => setStations(res.data)).catch(() => {});
  }, []);

  useEffect(() => {
    loadActiveCommuters();
  }, [stationCode]);

  const loadActiveCommuters = () => {
    api.get(`/gate/active?stationCode=${stationCode}`)
      .then((res) => setActiveCommuters(res.data))
      .catch(() => {});
  };

  const handleScan = async (e) => {
    e.preventDefault();
    setResult(null);
    setErrorMsg('');
    try {
      const { data } = await api.post('/gate/scan', {
        scanMode,
        tokenOrCardNumber,
        stationCode,
        direction,
      });
      setResult(data);
      loadActiveCommuters();
    } catch (err) {
      setErrorMsg(err.response?.data?.message || 'Gate Clearance Denied');
    }
  };

  return (
    <div className="grid-2">
      <div className="card">
        <div className="card-title">
          <span style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <ScanLine size={18} /> AFC Gate Scanner Simulator
          </span>
        </div>

        <form onSubmit={handleScan}>
          <div className="form-group">
            <label>AFC Gate Station</label>
            <select value={stationCode} onChange={(e) => setStationCode(e.target.value)}>
              {stations.map((s) => (
                <option key={s.id} value={s.stationCode}>
                  [{s.lineName}] {s.stationName} ({s.stationCode})
                </option>
              ))}
            </select>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label>Scan Mode</label>
              <select value={scanMode} onChange={(e) => setScanMode(e.target.value)}>
                <option value="QR_TICKET">QR_TICKET</option>
                <option value="SMART_CARD">SMART_CARD</option>
              </select>
            </div>
            <div className="form-group">
              <label>Gate Direction</label>
              <select value={direction} onChange={(e) => setDirection(e.target.value)}>
                <option value="ENTRY">ENTRY</option>
                <option value="EXIT">EXIT</option>
              </select>
            </div>
          </div>

          <div className="form-group">
            <label>{scanMode === 'QR_TICKET' ? 'QR Ticket Token' : 'Smart Card Number'}</label>
            <input
              required
              value={tokenOrCardNumber}
              onChange={(e) => setTokenOrCardNumber(e.target.value)}
              placeholder={scanMode === 'QR_TICKET' ? 'MP-QR-XXXXXXXXXXXX' : 'MP-CARD-1001'}
            />
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
            Validate Gate Scan
          </button>
        </form>

        {result && (
          <div className="feedback-box feedback-green">
            <div>✅ {result.message}</div>
            <div style={{ fontSize: '0.85rem', marginTop: '0.4rem', fontWeight: 500 }}>
              Commuter: {result.commuterName} | Status: {result.ticketStatus}
              {result.fareDeductedInr > 0 && ` | Fare Deducted: ₹${result.fareDeductedInr}`}
              {result.penaltyInr > 0 && ` | Penalty: ₹${result.penaltyInr}`}
              {result.remainingBalanceInr !== null && ` | Card Balance: ₹${result.remainingBalanceInr}`}
            </div>
          </div>
        )}

        {errorMsg && (
          <div className="feedback-box feedback-red">
            ❌ GATE BLOCKED: {errorMsg}
          </div>
        )}
      </div>

      <div className="card">
        <div className="card-title">
          <span style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <Users size={18} /> Active Commuters Entered at {stationCode}
          </span>
          <button className="btn btn-secondary btn-sm" onClick={loadActiveCommuters}>Refresh</button>
        </div>
        {activeCommuters.length === 0 ? (
          <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>No commuters currently in transit from {stationCode}.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Type</th>
                  <th>Token / Card</th>
                  <th>Commuter</th>
                  <th>Entered At</th>
                </tr>
              </thead>
              <tbody>
                {activeCommuters.map((c, idx) => (
                  <tr key={idx}>
                    <td>{c.type}</td>
                    <td><code>{c.identifier}</code></td>
                    <td>{c.commuterName}</td>
                    <td>{new Date(c.enteredAt).toLocaleTimeString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
