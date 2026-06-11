import React, { useEffect, useState } from 'react';
import { vendorApi } from '../api/vendors';
import RiskBadge from '../components/RiskBadge';
import { useNavigate } from 'react-router-dom';

const STATUS_FILTER = ['ALL', 'OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'];

export default function IncidentsPage() {
  const navigate   = useNavigate();
  const [incidents, setIncidents] = useState([]);
  const [total, setTotal]         = useState(0);
  const [page, setPage]           = useState(0);
  const [loading, setLoading]     = useState(true);
  const [filter, setFilter]       = useState('ALL');

  const pageSize = 15;

  const load = async () => {
    setLoading(true);
    try {
      const res = await vendorApi.getAllIncidents({
        page,
        size: pageSize,
        sort: 'createdAt,desc',
        ...(filter !== 'ALL' && { status: filter }),
      });
      setIncidents(res.data?.content || []);
      setTotal(res.data?.totalElements || 0);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [page, filter]);

  const handleResolve = async (incidentId) => {
    const notes = window.prompt('Resolution notes:');
    if (notes === null) return;
    try {
      await vendorApi.resolveIncident(incidentId, notes);
      load();
    } catch {
      alert('Failed to resolve incident');
    }
  };

  const statusColor = (s) => ({
    OPEN:        'bg-red-100 text-red-700',
    IN_PROGRESS: 'bg-yellow-100 text-yellow-700',
    RESOLVED:    'bg-green-100 text-green-700',
    CLOSED:      'bg-gray-100 text-gray-600',
  }[s] || 'bg-gray-100 text-gray-600');

  // Summary counts from current page (approximation)
  const openCount     = incidents.filter(i => i.status === 'OPEN').length;
  const criticalCount = incidents.filter(i => i.severity === 'CRITICAL').length;

  return (
    <div className="p-6 space-y-5">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Incident Management</h1>
        <p className="text-gray-500 text-sm">{total} total incidents across all vendors</p>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-4 gap-4">
        {[
          { label: 'Total', value: total, color: 'border-blue-400 text-blue-600' },
          { label: 'Open (page)', value: openCount, color: 'border-red-400 text-red-600' },
          { label: 'Critical (page)', value: criticalCount, color: 'border-orange-400 text-orange-600' },
          { label: 'Resolved (page)', value: incidents.filter(i => i.status === 'RESOLVED').length, color: 'border-green-400 text-green-600' },
        ].map(({ label, value, color }) => (
          <div key={label} className={`card border-l-4 ${color}`}>
            <p className="text-sm text-gray-500">{label}</p>
            <p className={`text-3xl font-bold mt-1 ${color.split(' ')[1]}`}>{value}</p>
          </div>
        ))}
      </div>

      {/* Filter */}
      <div className="flex gap-2">
        {STATUS_FILTER.map((s) => (
          <button
            key={s}
            onClick={() => { setFilter(s); setPage(0); }}
            className={`text-xs px-3 py-1.5 rounded-full border font-medium transition-colors ${
              filter === s
                ? 'bg-primary-600 text-white border-primary-600'
                : 'bg-white text-gray-600 border-gray-300 hover:border-gray-400'
            }`}
          >
            {s.replace(/_/g, ' ')}
          </button>
        ))}
      </div>

      {/* Table */}
      <div className="card p-0 overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 border-b border-gray-200">
            <tr>
              {['Title', 'Vendor', 'Severity', 'Status', 'Reported', 'Resolved', ''].map((h) => (
                <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase px-4 py-3">{h}</th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100">
            {loading ? (
              <tr><td colSpan={7} className="text-center py-12 text-gray-400 animate-pulse">Loading…</td></tr>
            ) : incidents.length === 0 ? (
              <tr>
                <td colSpan={7} className="text-center py-12">
                  <div className="text-4xl mb-2">🎉</div>
                  <p className="text-gray-400">No incidents found</p>
                </td>
              </tr>
            ) : incidents.map((inc) => (
              <tr key={inc.id} className="hover:bg-gray-50">
                <td className="px-4 py-3">
                  <p className="font-medium text-gray-800">{inc.title}</p>
                  {inc.description && (
                    <p className="text-xs text-gray-400 truncate max-w-[220px]">{inc.description}</p>
                  )}
                </td>
                <td className="px-4 py-3">
                  <button
                    onClick={() => navigate(`/vendors/${inc.vendorId}`)}
                    className="text-primary-600 hover:underline text-sm"
                  >
                    {inc.vendorName}
                  </button>
                </td>
                <td className="px-4 py-3"><RiskBadge level={inc.severity} /></td>
                <td className="px-4 py-3">
                  <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${statusColor(inc.status)}`}>
                    {inc.status?.replace(/_/g, ' ')}
                  </span>
                </td>
                <td className="px-4 py-3 text-gray-500 text-xs">
                  {inc.reportedAt ? new Date(inc.reportedAt).toLocaleDateString() : '—'}
                </td>
                <td className="px-4 py-3 text-gray-500 text-xs">
                  {inc.resolvedAt ? new Date(inc.resolvedAt).toLocaleDateString() : '—'}
                </td>
                <td className="px-4 py-3">
                  {inc.status === 'OPEN' && (
                    <button
                      onClick={() => handleResolve(inc.id)}
                      className="text-xs text-green-600 hover:text-green-800 font-medium"
                    >
                      Resolve
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        {total > pageSize && (
          <div className="flex items-center justify-between px-4 py-3 border-t border-gray-100 text-sm text-gray-600">
            <span>Page {page + 1} of {Math.ceil(total / pageSize)}</span>
            <div className="flex gap-2">
              <button disabled={page === 0} onClick={() => setPage(p => p - 1)}
                className="btn-secondary py-1 px-3 disabled:opacity-40">Prev</button>
              <button disabled={(page + 1) * pageSize >= total} onClick={() => setPage(p => p + 1)}
                className="btn-secondary py-1 px-3 disabled:opacity-40">Next</button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
