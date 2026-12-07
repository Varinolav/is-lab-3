import React, { useState } from 'react';
import { api } from './api.js';

export default function FaultButtons() {
  const [dbDown, setDbDown] = useState(false);
  const [s3Down, setS3Down] = useState(false);
  const [runtimeError, setRuntimeError] = useState(false);

  async function toggleDb() {
    const text = await api(`fault/db/${dbDown ? 'on' : 'off'}`, { method: 'POST' });
    setDbDown(text.endsWith('true'));
  }

  async function toggleS3() {
    const text = await api(`fault/s3/${s3Down ? 'on' : 'off'}`, { method: 'POST' });
    setS3Down(text.endsWith('true'));
  }

  async function toggleRuntime() {
    const text = await api(`fault/runtime/${runtimeError ? 'off' : 'on'}`, { method: 'POST' });
    setRuntimeError(text.endsWith('true'));
  }

  return <>
    <button className="button ghost" onClick={toggleDb}>{dbDown ? 'Включить БД' : 'Отключить БД'}</button>
    <button className="button ghost" onClick={toggleS3}>{s3Down ? 'Включить S3' : 'Отключить S3'}</button>
    <button className="button ghost" onClick={toggleRuntime}>
      {runtimeError ? 'Убрать RuntimeException' : 'Включить RuntimeException'}
    </button>
  </>;
}
