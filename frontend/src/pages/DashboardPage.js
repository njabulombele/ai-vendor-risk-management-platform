import React, { useEffect, useState } from 'react';
import {
  PieChart, Pie, Cell, Tooltip, ResponsiveContainer,
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Legend,
  LineChart, Line,
} from 'recharts';
import { vendorApi } from '../api/vendors';
import { documentApi } from '../api/documents';
import StatCard from '../components/StatCard';
import RiskBadge from '../components/RiskBadge';

const RISK_COLORS = {
  CRITICAL: '#dc2626',
  HIGH:     '#ea580c',
  MEDIUM:   '#ca8a04',
  LOW:      '#16a34a',
};

export default function DashboardPage() {
  const [summary, setSummary]         = useState(null);
  const [expiring, setExpiring]       = useState([]);
  const [incidents, setIncidents]     = useState([]);
  const [highRisk, setHighRisk]       = useState([]);
  const [loading, setLoading]         = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const [s, exp, inc, hr] = await Promise.all([
          vendorApi.getRiskSummary(),
          documentApi.getExpiring(30),
          vendorApi.getAllIncidents({ size: 5, sort: 'createdAt,desc' }),
          vendorApi.getByRiskCategory('CRITICAL', { size: 5 }),
        ]);
        setSummary(s.data);
        setExpiring(exp.data);
        setIncidents(inc.data?.content || []);
        setHighRisk(hr.data?.content || []);
      } catch (e) {
        console.error('Dashboard load error', e);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full">
        <div className="text-gray-500 text-lg animate-pulse">Loading dashboard…</div>
      </div>
    );
  }

  const riskPieData = summary
    ? [
        { name: 'Critical', value: summary.criticalVendors, color: RISK_COLORS.CRITICAL },
        { name: 'High',     value: summary.highVendors,     color: RISK_COLORS.HIGH },
        { name: 'Medium',   value: summary.mediumVendors,   color: RISK_COLORS.MEDIUM },
        { name: 'Low',      value: summary.lowVendors,      color: RISK_COLORS.LOW },
      ]
    : [];

  const industryData = summary?.vendorsByIndustry
    ? Object.entries(summary.vendorsByIndustry).map(([name, count]) => ({ name, count }))
    : [];

  const countryData = summary?.vendorsByCountry
    ? Object.entries(summary.vendorsByCountry)
        .sort((a, b) => b[1] - a[1])
        .slice(0, 8)
        .map(([name, count]) => ({ name, count }))
    : [];

  return (
    <div className="p-6 space-y-6">
      {/* Page header */}
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Risk Dashboard</h1>
        <p className="text-gray-500 text-sm mt-1">Real-time vendor risk and compliance overview</p>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <StatCard title="Total Vendors"    value={summary?.totalVendors}    icon="🏢" color="blue" />
        <StatCard title="Critical Risk"    value={summary?.criticalVendors} icon="🔴" color="red"
          subtitle="Requires immediate attention" />
        <StatCard title="Open Incidents"   value={summary?.openIncidents}   icon="⚠️" color="orange" />
        <StatCard title="Avg Risk Score"   value={summary?.averageRiskScore?.toFixed(1)}
          subtitle="Out of 100" icon="📈" color="yellow" />
      </div>

      {/* Charts row */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Risk distribution pie */}
        <div className="card">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Vendor Risk Distribution</h2>
          <ResponsiveContainer width="100%" height={220}>
            <PieChart>
              <Pie data={riskPieData} dataKey="value" cx="50%" cy="50%"
                outerRadius={80} label={({ name, value }) => `${name}: ${value}`}>
                {riskPieData.map((entry) => (
                  <Cell key={entry.name} fill={entry.color} />
                ))}
              </Pie>
              <Tooltip />
            </PieChart>
          </ResponsiveContainer>
          <div className="flex flex-wrap gap-3 mt-2 justify-center">
            {riskPieData.map((d) => (
              <span key={d.name} className="flex items-center gap-1 text-xs text-gray-600">
                <span className="w-2.5 h-2.5 rounded-full inline-block" style={{ background: d.color }} />
                {d.name}
              </span>
            ))}
          </div>
        </div>

        {/* Vendors by industry */}
        <div className="card lg:col-span-2">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">Vendors by Industry</h2>
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={industryData} layout="vertical">
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis type="number" tick={{ fontSize: 11 }} />
              <YAxis type="category" dataKey="name" width={120} tick={{ fontSize: 11 }} />
              <Tooltip />
              <Bar dataKey="count" fill="#3b82f6" radius={[0, 4, 4, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Bottom row */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Expiring documents */}
        <div className="card">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">
            ⏰ Expiring Documents
            <span className="ml-2 text-xs bg-orange-100 text-orange-700 px-2 py-0.5 rounded-full">
              Next 30 days
            </span>
          </h2>
          {expiring.length === 0 ? (
            <p className="text-sm text-gray-400 text-center py-6">No documents expiring soon ✅</p>
          ) : (
            <ul className="space-y-2">
              {expiring.slice(0, 6).map((doc) => (
                <li key={doc.id} className="flex items-start justify-between text-sm">
                  <div>
                    <p className="font-medium text-gray-800 truncate max-w-[160px]">{doc.vendorName}</p>
                    <p className="text-xs text-gray-500">{doc.documentType?.replace(/_/g, ' ')}</p>
                  </div>
                  <span className="text-xs text-orange-600 font-medium whitespace-nowrap">
                    {doc.expiryDate ? new Date(doc.expiryDate).toLocaleDateString() : '—'}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Critical vendors */}
        <div className="card">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">
            🔴 Critical Risk Vendors
          </h2>
          {highRisk.length === 0 ? (
            <p className="text-sm text-gray-400 text-center py-6">No critical vendors 🎉</p>
          ) : (
            <ul className="space-y-3">
              {highRisk.map((v) => (
                <li key={v.id} className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-medium text-gray-800">{v.name}</p>
                    <p className="text-xs text-gray-500">{v.industry} · {v.country}</p>
                  </div>
                  <span className="text-sm font-bold text-red-600">
                    {v.riskScore != null ? v.riskScore.toFixed(0) : '—'}
                  </span>
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Recent incidents */}
        <div className="card">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">🚨 Recent Incidents</h2>
          {incidents.length === 0 ? (
            <p className="text-sm text-gray-400 text-center py-6">No recent incidents</p>
          ) : (
            <ul className="space-y-3">
              {incidents.map((inc) => (
                <li key={inc.id} className="text-sm">
                  <div className="flex items-center justify-between">
                    <p className="font-medium text-gray-800 truncate max-w-[160px]">{inc.title}</p>
                    <RiskBadge level={inc.severity} />
                  </div>
                  <p className="text-xs text-gray-500 mt-0.5">{inc.vendorName}</p>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>

      {/* Vendors by country bar */}
      {countryData.length > 0 && (
        <div className="card">
          <h2 className="text-sm font-semibold text-gray-700 mb-4">🌍 Vendors by Country</h2>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={countryData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" tick={{ fontSize: 11 }} />
              <YAxis tick={{ fontSize: 11 }} />
              <Tooltip />
              <Bar dataKey="count" fill="#6366f1" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  );
}
