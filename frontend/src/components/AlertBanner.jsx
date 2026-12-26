import { useEffect, useState } from 'react';
import { AlertTriangle, Info, OctagonAlert } from 'lucide-react';
import api from '../api/client';

export default function AlertBanner() {
  const [alerts, setAlerts] = useState([]);

  useEffect(() => {
    api.get('/alerts')
      .then((res) => setAlerts(res.data))
      .catch(() => {});
  }, []);

  if (!alerts.length) return null;

  return (
    <div>
      {alerts.map((alert) => (
        <div key={alert.id} className={`alert-banner ${alert.severity}`}>
          {alert.severity === 'SUSPENDED' ? (
            <OctagonAlert size={16} />
          ) : alert.severity === 'DELAY' ? (
            <AlertTriangle size={16} />
          ) : (
            <Info size={16} />
          )}
          <strong>[{alert.lineName} Line — {alert.severity}]</strong>
          <span>{alert.message}</span>
        </div>
      ))}
    </div>
  );
}
