import React, { useEffect, useState } from 'react';
import api from '../api/axios';

export default function AuditPage() {
  const [logs, setLogs]     = useState([]);
  const [total, setTotal]   = useState(0);
  const [page, setPage]     = useState(0);
  const [loading, setLoading] = useState(true);

  const pageSize = 20;

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        // Fetch audit logs from user service through the gateway
        const res = await api.get('/api/v1/audit-logs', {
          params: { page, size: pageSize, sort: 'createdAt,desc' },
        });
        setLogs(res.data?.content || []);
        setTotal(res.data?.totalElements || 0);
      } catch (e) {
        // Gracefully handle if audit endpoint doesn't exist yet
        console.error('Audit log fetch failed', e);
        setLogs([]);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [page]);

  const actionColor = (action) => {
    if (action?.includes('DELETE')) return 'text-red-600';
    if (action?.includes('LOGIN_FAILED')) return 'text-orange-600';
    if (action?.includes('CREATE') || action?.includes('REGISTER')) return 'text-green-600';
    if (action?.includes('UPDATE')) return 'text-blue-600';
    return 'text-gray-600';
  };

  return (
    <div className="p-6 space-y-5">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Audit Trail</h1>
        <p className="text-gray-500 text-sm">Immutable log of all platform actions — {total} total entries</p>
      </div>

      {/* Info banner */}
      <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 text-sm text-blue-800 flex gap-3">
        <span className="text-xl">🔍</span>
        <div>
          <p className="font-medium">Immutable Audit Log</p>
          <p className="text-blue-600 mt-0.5">
            Every create, update, delete and login event is recorded with actor identity,
            IP address, timestamp and outcome. Logs cannot be modified or deleted.
          </p>
        </div>
      </div>

      <div className="card p-0 overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 border-b border-gray-200">
            <tr>
              {['Timestamp', 'Actor', 'Action', 'Resource', 'Resource ID', 'IP Address', 'Result'].map((h) => (
                <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase px-4 py-3">{h}</th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100">
            {loading ? (
              <tr><td colSpan={7} className="text-center py-12 text-gray-400 animate-pulse">Loading…</td></tr>
            ) : logs.length === 0 ? (
              <tr>
                <td colSpan={7} className="text-center py-12">
                  <div className="text-4xl mb-2">📋</div>
                  <p className="text-gray-400">No audit logs found</p>
                  <p className="text-xs text-gray-300 mt-1">
                    Logs will appear here as users interact with the platform
                  </p>
                </td>
              </tr>
            ) : logs.map((log) => (
              <tr key={log.id} className="hover:bg-gray-50 font-mono text-xs">
                <td className="px-4 py-3 text-gray-500 whitespace-nowrap">
                  {log.createdAt ? new Date(log.createdAt).toLocaleString() : '—'}
                </td>
                <td className="px-4 py-3">
                  <p className="font-medium text-gray-800 font-sans">{log.actorEmail}</p>
                </td>
                <td className={`px-4 py-3 font-bold ${actionColor(log.action)}`}>
                  {log.action}
                </td>
                <td className="px-4 py-3 text-gray-600">{log.resourceType}</td>
                <td className="px-4 py-3 text-gray-400 truncate max-w-[100px]">{log.resourceId || '—'}</td>
                <td className="px-4 py-3 text-gray-400">{log.ipAddress || '—'}</td>
                <td className="px-4 py-3">
                  <span className={`text-xs px-2 py-0.5 rounded-full font-medium font-sans ${
                    log.success ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                  }`}>
                    {log.success ? 'Success' : 'Failed'}
                  </span>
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
