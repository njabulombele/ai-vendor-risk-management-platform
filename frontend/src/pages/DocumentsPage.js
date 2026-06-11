import React, { useEffect, useState } from 'react';
import { documentApi } from '../api/documents';

const STATUS_COLORS = {
  APPROVED:       'bg-green-100 text-green-700',
  PENDING_REVIEW: 'bg-yellow-100 text-yellow-700',
  REJECTED:       'bg-red-100 text-red-700',
  EXPIRED:        'bg-gray-100 text-gray-600',
  UNDER_ANALYSIS: 'bg-blue-100 text-blue-700',
};

export default function DocumentsPage() {
  const [expiring, setExpiring] = useState([]);
  const [loading, setLoading]   = useState(true);
  const [daysAhead, setDaysAhead] = useState(30);

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const res = await documentApi.getExpiring(daysAhead);
        setExpiring(res.data || []);
      } catch (e) {
        console.error(e);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [daysAhead]);

  const handleDownload = async (docId, fileName) => {
    try {
      const res = await documentApi.getDownloadUrl(docId);
      window.open(res.data.url, '_blank');
    } catch {
      alert('Could not get download URL');
    }
  };

  const daysUntil = (dateStr) => {
    if (!dateStr) return null;
    const diff = Math.ceil((new Date(dateStr) - new Date()) / (1000 * 60 * 60 * 24));
    return diff;
  };

  return (
    <div className="p-6 space-y-5">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Compliance Documents</h1>
          <p className="text-gray-500 text-sm">Track expiry dates, compliance status and AI analysis</p>
        </div>
        <div className="flex items-center gap-2 text-sm">
          <span className="text-gray-500">Show expiring within</span>
          <select
            value={daysAhead}
            onChange={(e) => setDaysAhead(Number(e.target.value))}
            className="border border-gray-300 rounded-lg px-3 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500"
          >
            {[7, 14, 30, 60, 90].map((d) => (
              <option key={d} value={d}>{d} days</option>
            ))}
          </select>
        </div>
      </div>

      {/* Summary cards */}
      <div className="grid grid-cols-3 gap-4">
        <div className="card border-l-4 border-orange-400">
          <p className="text-sm text-gray-500">Expiring Soon</p>
          <p className="text-3xl font-bold text-orange-600 mt-1">{expiring.length}</p>
          <p className="text-xs text-gray-400 mt-1">Within {daysAhead} days</p>
        </div>
        <div className="card border-l-4 border-red-400">
          <p className="text-sm text-gray-500">Expiring in 7 days</p>
          <p className="text-3xl font-bold text-red-600 mt-1">
            {expiring.filter(d => daysUntil(d.expiryDate) != null && daysUntil(d.expiryDate) <= 7).length}
          </p>
          <p className="text-xs text-gray-400 mt-1">Critical action needed</p>
        </div>
        <div className="card border-l-4 border-blue-400">
          <p className="text-sm text-gray-500">AI Analyzed</p>
          <p className="text-3xl font-bold text-blue-600 mt-1">
            {expiring.filter(d => d.aiAnalyzed).length}
          </p>
          <p className="text-xs text-gray-400 mt-1">Of {expiring.length} expiring docs</p>
        </div>
      </div>

      {/* Documents table */}
      <div className="card p-0 overflow-hidden">
        <div className="px-4 py-3 border-b border-gray-100 bg-gray-50">
          <h2 className="text-sm font-semibold text-gray-700">Documents Expiring Within {daysAhead} Days</h2>
        </div>
        <table className="w-full text-sm">
          <thead className="border-b border-gray-100">
            <tr>
              {['File', 'Vendor', 'Document Type', 'Status', 'Expiry Date', 'Days Left', 'AI Score', ''].map((h) => (
                <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase px-4 py-3">{h}</th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100">
            {loading ? (
              <tr><td colSpan={8} className="text-center py-12 text-gray-400 animate-pulse">Loading…</td></tr>
            ) : expiring.length === 0 ? (
              <tr>
                <td colSpan={8} className="text-center py-12">
                  <div className="text-4xl mb-2">✅</div>
                  <p className="text-gray-400">No documents expiring within {daysAhead} days</p>
                </td>
              </tr>
            ) : expiring.map((doc) => {
              const days = daysUntil(doc.expiryDate);
              return (
                <tr key={doc.id} className={`hover:bg-gray-50 ${days != null && days <= 7 ? 'bg-red-50' : ''}`}>
                  <td className="px-4 py-3">
                    <p className="font-medium text-gray-800 truncate max-w-[180px]">{doc.originalFileName}</p>
                  </td>
                  <td className="px-4 py-3 text-gray-600">{doc.vendorName}</td>
                  <td className="px-4 py-3 text-gray-600">{doc.documentType?.replace(/_/g, ' ')}</td>
                  <td className="px-4 py-3">
                    <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${STATUS_COLORS[doc.status] || 'bg-gray-100 text-gray-600'}`}>
                      {doc.status?.replace(/_/g, ' ')}
                    </span>
                  </td>
                  <td className="px-4 py-3 text-gray-600">
                    {doc.expiryDate ? new Date(doc.expiryDate).toLocaleDateString() : '—'}
                  </td>
                  <td className="px-4 py-3">
                    {days != null ? (
                      <span className={`font-bold text-sm ${days <= 7 ? 'text-red-600' : days <= 14 ? 'text-orange-500' : 'text-yellow-600'}`}>
                        {days}d
                      </span>
                    ) : '—'}
                  </td>
                  <td className="px-4 py-3">
                    {doc.aiAnalyzed
                      ? <span className={`font-bold text-sm ${doc.aiRiskScore >= 50 ? 'text-red-600' : 'text-green-600'}`}>
                          {doc.aiRiskScore?.toFixed(1)}
                        </span>
                      : <span className="text-xs text-gray-400 italic">—</span>
                    }
                  </td>
                  <td className="px-4 py-3">
                    <button
                      onClick={() => handleDownload(doc.id, doc.originalFileName)}
                      className="text-xs text-primary-600 hover:text-primary-800 font-medium"
                    >
                      Download
                    </button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      <p className="text-xs text-gray-400">
        To upload documents, navigate to a vendor's detail page and use the Documents tab.
        Documents are stored securely in AWS S3 with server-side encryption.
      </p>
    </div>
  );
}
