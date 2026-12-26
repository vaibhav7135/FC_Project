import { useEffect, useState } from 'react';
import { QRCodeSVG } from 'qrcode.react';
import { CreditCard, Navigation, QrCode, Wallet } from 'lucide-react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function CommuterPortal() {
  const { user } = useAuth();
  const [stations, setStations] = useState([]);
  const [fromCode, setFromCode] = useState('PCMC');
  const [toCode, setToCode] = useState('SWARGATE');
  const [fare, setFare] = useState(null);
  const [ticketType, setTicketType] = useState('SINGLE');
  const [paymentMethod, setPaymentMethod] = useState('SMART_CARD');
  const [tickets, setTickets] = useState([]);
  const [smartCard, setSmartCard] = useState(null);
  const [cardMissing, setCardMissing] = useState(false);
  const [linkCardNum, setLinkCardNum] = useState('');
  const [rechargeAmt, setRechargeAmt] = useState('200');
  const [msg, setMsg] = useState({ type: '', text: '' });

  useEffect(() => {
    api.get('/metro/stations').then((res) => setStations(res.data)).catch(() => {});
    if (user?.role === 'COMMUTER') {
      loadCommuterData();
    }
  }, [user]);

  const loadCommuterData = () => {
    api.get('/tickets/my').then((res) => setTickets(res.data)).catch(() => {});
    api.get('/smartcard/me')
      .then((res) => { setSmartCard(res.data); setCardMissing(false); })
      .catch((err) => {
        if (err.response?.status === 404) setCardMissing(true);
      });
  };

  const calculateFare = async (e) => {
    e?.preventDefault();
    setMsg({ type: '', text: '' });
    try {
      const { data } = await api.get(`/metro/fare?from=${fromCode}&to=${toCode}`);
      setFare(data);
    } catch (err) {
      setFare(null);
      setMsg({ type: 'red', text: err.response?.data?.message || 'Unable to calculate fare' });
    }
  };

  const bookTicket = async () => {
    setMsg({ type: '', text: '' });
    try {
      const { data } = await api.post('/tickets/book', {
        fromStationCode: fromCode,
        toStationCode: toCode,
        ticketType,
        paymentMethod,
      });
      setTickets([data, ...tickets]);
      if (paymentMethod === 'SMART_CARD') {
        loadCommuterData();
      }
      setMsg({ type: 'green', text: `QR Ticket ${data.qrToken} booked! Fare: INR ${data.farePaidInr} (${paymentMethod === 'SMART_CARD' ? 'deducted from Smart Card' : 'paid via UPI'})` });
    } catch (err) {
      setMsg({ type: 'red', text: err.response?.data?.message || 'Booking failed' });
    }
  };

  const linkSmartCard = async (e) => {
    e.preventDefault();
    try {
      const { data } = await api.post('/smartcard/link', { cardNumber: linkCardNum });
      setSmartCard(data);
      setCardMissing(false);
      setMsg({ type: 'green', text: `Linked Smart Card ${data.cardNumber}` });
    } catch (err) {
      setMsg({ type: 'red', text: err.response?.data?.message || 'Failed to link card' });
    }
  };

  const rechargeSmartCard = async (e) => {
    e.preventDefault();
    try {
      const { data } = await api.post('/smartcard/recharge', { amountInr: Number(rechargeAmt) });
      setSmartCard(data);
      setMsg({ type: 'green', text: `Recharged INR ${rechargeAmt}. New Balance: INR ${data.balanceInr}` });
    } catch (err) {
      setMsg({ type: 'red', text: err.response?.data?.message || 'Recharge failed' });
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      {msg.text && (
        <div className={`feedback-box feedback-${msg.type}`} style={{ marginTop: 0 }}>
          {msg.text}
        </div>
      )}

      <div className="grid-2">
        {/* Route & Fare Planner + QR Booking */}
        <div className="card">
          <div className="card-title">
            <span style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <Navigation size={18} /> Route &amp; Fare Calculator
            </span>
          </div>
          <form onSubmit={calculateFare}>
            <div className="form-group">
              <label>Origin Station</label>
              <select value={fromCode} onChange={(e) => setFromCode(e.target.value)}>
                {stations.map((s) => (
                  <option key={s.id} value={s.stationCode}>
                    [{s.lineName}] {s.stationName} ({s.stationCode})
                  </option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Destination Station</label>
              <select value={toCode} onChange={(e) => setToCode(e.target.value)}>
                {stations.map((s) => (
                  <option key={s.id} value={s.stationCode}>
                    [{s.lineName}] {s.stationName} ({s.stationCode})
                  </option>
                ))}
              </select>
            </div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
              Calculate Fare
            </button>
          </form>

          {fare && (
            <div style={{ marginTop: '1rem', padding: '1rem', background: 'var(--surface-alt)', borderRadius: 10, border: '1px solid var(--border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                <strong>{fare.fromStationName} → {fare.toStationName}</strong>
                <span>{fare.stationHops} hops</span>
              </div>
              {fare.interchangeRequired && (
                <p style={{ fontSize: '0.84rem', color: 'var(--warning)', fontWeight: 600, marginBottom: '0.5rem' }}>
                  Interchange required at {fare.interchangeStation}
                </p>
              )}
              <div className="grid-3" style={{ marginTop: '0.5rem' }}>
                <div>
                  <div className="stat-label">Single QR</div>
                  <strong>₹{fare.singleTicketFareInr}</strong>
                </div>
                <div>
                  <div className="stat-label">Return QR</div>
                  <strong>₹{fare.returnTicketFareInr}</strong>
                </div>
                <div>
                  <div className="stat-label">Smart Card (-10%)</div>
                  <strong style={{ color: 'var(--primary)' }}>₹{fare.smartCardFareInr}</strong>
                </div>
              </div>

              {user?.role === 'COMMUTER' ? (
                <div style={{ marginTop: '0.9rem', display: 'flex', gap: '0.5rem', alignItems: 'center', flexWrap: 'wrap' }}>
                  <select value={ticketType} onChange={(e) => setTicketType(e.target.value)} style={{ flex: '1 1 130px' }}>
                    <option value="SINGLE">SINGLE (₹{fare.singleTicketFareInr})</option>
                    <option value="RETURN">RETURN (₹{fare.returnTicketFareInr})</option>
                  </select>
                  <select value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)} style={{ flex: '1 1 150px' }}>
                    <option value="SMART_CARD">Smart Card Wallet</option>
                    <option value="UPI">UPI / Instant Pay</option>
                  </select>
                  <button type="button" className="btn btn-primary" onClick={bookTicket}>
                    <QrCode size={16} /> Book QR Ticket
                  </button>
                </div>
              ) : (
                <p style={{ marginTop: '0.75rem', fontSize: '0.83rem', color: 'var(--text-muted)' }}>
                  Sign in as a Commuter to book QR tickets or manage your Smart Card.
                </p>
              )}
            </div>
          )}
        </div>

        {/* Digital Smart Card Wallet */}
        <div className="card">
          <div className="card-title">
            <span style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <Wallet size={18} /> Metro Smart Card Wallet
            </span>
            <span className="badge badge-Aqua">10% Loyalty Discount</span>
          </div>

          {!user || user.role !== 'COMMUTER' ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
              Sign in with a Commuter account (e.g. <code>commuter@metropulse.in</code>) to view and top up your Metro Smart Card.
            </p>
          ) : cardMissing ? (
            <form onSubmit={linkSmartCard}>
              <p style={{ fontSize: '0.88rem', marginBottom: '0.75rem', color: 'var(--text-muted)' }}>
                No Smart Card linked yet. Enter a card number to link:
              </p>
              <div className="form-group">
                <label>Card Number</label>
                <input
                  required
                  value={linkCardNum}
                  onChange={(e) => setLinkCardNum(e.target.value)}
                  placeholder="MP-CARD-2026"
                />
              </div>
              <button className="btn btn-primary">Link Smart Card</button>
            </form>
          ) : smartCard ? (
            <>
              <div className="smart-card-visual">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <span style={{ fontSize: '0.82rem', opacity: 0.85 }}>METROPULSE SMART CARD</span>
                  <CreditCard size={20} />
                </div>
                <div style={{ fontSize: '1.25rem', fontWeight: 700, letterSpacing: '1px', margin: '0.6rem 0' }}>
                  {smartCard.cardNumber}
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end' }}>
                  <div>
                    <div style={{ fontSize: '0.75rem', opacity: 0.8 }}>AVAILABLE BALANCE</div>
                    <div style={{ fontSize: '1.65rem', fontWeight: 800 }}>₹{smartCard.balanceInr}</div>
                  </div>
                  <span className="badge badge-EXITED">{smartCard.status}</span>
                </div>
              </div>

              <form onSubmit={rechargeSmartCard} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
                <input
                  type="number"
                  min="50"
                  step="10"
                  value={rechargeAmt}
                  onChange={(e) => setRechargeAmt(e.target.value)}
                  placeholder="Amount (min ₹50)"
                />
                <button type="submit" className="btn btn-primary">Recharge</button>
              </form>

              <div className="table-wrap" style={{ maxHeight: 210, overflowY: 'auto' }}>
                <table>
                  <thead>
                    <tr>
                      <th>Type</th>
                      <th>Amount</th>
                      <th>Balance</th>
                      <th>Details</th>
                    </tr>
                  </thead>
                  <tbody>
                    {smartCard.transactions?.map((tx) => (
                      <tr key={tx.id}>
                        <td>{tx.txType}</td>
                        <td>{tx.txType === 'RECHARGE' ? '+' : '-'}₹{tx.amountInr}</td>
                        <td>₹{tx.balanceAfterInr}</td>
                        <td>{tx.description}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          ) : (
            <p>Loading Smart Card...</p>
          )}
        </div>
      </div>

      {/* Booked QR Tickets */}
      {user?.role === 'COMMUTER' && (
        <div className="card">
          <div className="card-title">My QR Journey Tickets</div>
          {tickets.length === 0 ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>No QR tickets booked yet.</p>
          ) : (
            <div className="grid-2">
              {tickets.map((t) => (
                <div key={t.id} className="qr-ticket-card">
                  <div>
                    <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center', marginBottom: '0.35rem' }}>
                      <span className={`badge badge-${t.status}`}>{t.status}</span>
                      <span style={{ fontSize: '0.8rem', fontWeight: 600 }}>{t.ticketType}</span>
                    </div>
                    <div style={{ fontWeight: 700, fontSize: '1rem' }}>
                      {t.fromStationName} → {t.toStationName}
                    </div>
                    <div style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>
                      Token: <code>{t.qrToken}</code> • Fare: <strong>₹{t.farePaidInr}</strong>
                    </div>
                    <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)' }}>
                      Valid until: {new Date(t.validUntil).toLocaleString()}
                    </div>
                  </div>
                  <QRCodeSVG value={t.qrToken} size={86} />
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
