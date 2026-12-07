import React, { useEffect, useState } from 'react';
import { api } from './api.js';

export default function CacheLogToggle() {
  const [enabled, setEnabled] = useState(null);

  useEffect(() => {
    api('cache-statistics').then((data) => setEnabled(data.enabled)).catch(() => {});
  }, []);

  async function toggle() {
    const data = await api('cache-statistics', { method: 'PUT', body: JSON.stringify({ enabled: !enabled }) });
    setEnabled(data.enabled);
  }

  if (enabled === null) return null;
  return <button className="button ghost" onClick={toggle}>
    {enabled ? 'Выключить логирование L2-кэша' : 'Включить логирование L2-кэша'}
  </button>;
}
