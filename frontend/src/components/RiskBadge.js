import React from 'react';

const config = {
  CRITICAL: { label: 'Critical', cls: 'badge-critical' },
  HIGH:     { label: 'High',     cls: 'badge-high' },
  MEDIUM:   { label: 'Medium',   cls: 'badge-medium' },
  LOW:      { label: 'Low',      cls: 'badge-low' },
};

export default function RiskBadge({ level }) {
  const c = config[level] || { label: level, cls: 'badge-medium' };
  return <span className={c.cls}>{c.label}</span>;
}
