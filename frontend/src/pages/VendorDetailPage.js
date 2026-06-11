import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { vendorApi } from '../api/vendors';
import { documentApi } from '../api/documents';
import RiskBadge from '../components/RiskBadge';

const TABS = ['Overview', 'Documents', 'Incidents', 'AI Assessment'];

export default function VendorDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [vendor, setVendor]       = useState(null);
  const [documents, setDocuments] = useState([]);
  const [incidents, setIncidents] = useState([]);
  const [activeTab, setActiveTab] = useState('Overview');
  const [loading, setLoading]     = useState(true);

  // Incident form
  const [incForm, setIncForm]     = useState({ title: '', description: '', severity: 'MEDIUM' });
  const [incSaving, setIncSaving] = useState(false);
  const [showIncModal, setShowIncModal] = useState(false);

  useEffect(() => {
    const load = async () => {
      try {
        const [v, d, inc] = await Promise.all([
          vendorApi.getById(id),
          documentApi.getByVendor(id, { size: 20 }),
          vendorApi.getIncidents(id, { size: 20 }),
        ]);
        setVendor(v.data);
        setDocuments(d.data?.content || []);
        setIncidents(inc.data?.content || []);
      } catch (e) {
        console.error(e);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id]);

  const handleReportIncident = async (e) => {
    e.preventDefault();
    setIncSaving(true);
    try {
      await vendorApi.reportIncident(id, incForm);
      const inc = await vendorApi.getIncidents(id, { size: 20 });
      setIncidents(inc.data?.content || []);
      setShowIncModal(false);
      setIncForm({ title: '', description: '', severity: 'MEDIUM' });
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to report incident');
    } finally {
      setIncSaving(false);
    }
  };

  const handleResolve = async (incidentId) => {
    const notes = window.prompt('Resolution notes:');
    if (notes === null) return;
    try {
      await vendorApi.resolveIncident(incidentId, notes);
      const inc = await vendorApi.getIncidents(id, { size: 20 });
      setIncidents(inc.data?.content || []);
    } catch (e) {
      alert('Failed to resolve incident');
    }
  };

  if (loading) return (
    <div className="flex items-center justify-center h-full">
      <p className="text-gray-400 animate-pulse">Loading vendor…</p>
    </div>
  );

  if (!vendor) return (
    <div className="p-6 text-center text-gray-500">
      Vendor not found. <button onClick={() => navigate('/vendors')} className="text-primary-600 hover:underline">Go back</button>
    </div>
  );

  const riskScoreColor = vendor.riskScore >= 75 ? 'text-red-600'
    : vendor.riskScore >= 50 ? 'text-orange-500'
    : vendor.riskScore >= 25 ? 'text-yellow-600'
    : 'text-green-600';

  return (
    <div className="p-6 space-y-5">
      {/* Back + Header */}
      <button onClick={() => navigate('/vendors')} className="text-sm text-gray-500 hover:text-gray-700 flex items-center gap-1">
        ← Back to Vendors
      </button>

      <div className="flex items-start justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">{vendor.name}</h1>
          <p className="text-gray-500 text-sm mt-1">{vendor.registrationNumber} · {vendor.industry} · {vendor.country}</p>
        </div>
        <div className="flex items-center gap-3">
          <RiskBadge level={vendor.riskCategory} />
          <span className={`text-2xl font-bold ${riskScoreColor}`}>
            {vendor.riskScore != null ? vendor.riskScore.toFixed(1) : '—'}
            <span className="text-sm font-normal text-gray-400">/100</span>
          </span>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex gap-1 border-b border-gray-200">
        {TABS.map((tab) => (
          <button
            key={tab}
            onClick={() => setActiveTab(tab)}
            className={`px-4 py-2 text-sm font-medium border-b-2 transition-colors ${
              activeTab === tab
                ? 'border-primary-600 text-primary-600'
                : 'border-transparent text-gray-500 hover:text-gray-700'
            }`}
          >
            {tab}
          </button>
        ))}
      </div>

      {/* Overview Tab */}
      {activeTab === 'Overview' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div className="card space-y-3">
            <h3 className="font-semibold text-gray-800">Vendor Details</h3>
            {[
              ['Status', <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${vendor.status === 'ACTIVE' ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`}>{vendor.status}</span>],
              ['Website', vendor.website ? <a href={vendor.website} target="_blank" rel="noreferrer" className="text-primary-600 hover:underline text-sm">{vendor.website}</a> : '—'],
              ['Contract Start', vendor.contractStartDate ? new Date(vendor.contractStartDate).toLocaleDateString() : '—'],
              ['Contract End', vendor.contractEndDate ? new Date(vendor.contractEndDate).toLocaleDateString() : '—'],
              ['Last Assessment', vendor.lastAssessmentDate ? new Date(vendor.lastAssessmentDate).toLocaleDateString() : 'Not assessed'],
              ['Total Incidents', vendor.incidentCount ?? 0],
            ].map(([label, value]) => (
              <div key={label} className="flex justify-between text-sm">
                <span className="text-gray-500">{label}</span>
                <span className="font-medium text-gray-800">{value}</span>
              </div>
            ))}
          </div>
          <div className="card space-y-3">
            <h3 className="font-semibold text-gray-800">Primary Contact</h3>
            {[
              ['Name', vendor.primaryContactName || '—'],
              ['Email', vendor.primaryContactEmail || '—'],
              ['Phone', vendor.primaryContactPhone || '—'],
              ['Owner', vendor.ownerEmail || '—'],
            ].map(([label, value]) => (
              <div key={label} className="flex justify-between text-sm">
                <span className="text-gray-500">{label}</span>
                <span className="font-medium text-gray-800">{value}</span>
              </div>
            ))}
            {vendor.description && (
              <div className="pt-2 border-t border-gray-100">
                <p className="text-xs text-gray-500 leading-relaxed">{vendor.description}</p>
              </div>
            )}
          </div>
        </div>
      )}

      {/* Documents Tab */}
      {activeTab === 'Documents' && (
        <div className="card p-0 overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-50 border-b">
              <tr>
                {['Document', 'Type', 'Status', 'Expiry', 'AI Score', ''].map((h) => (
                  <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase px-4 py-3">{h}</th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {documents.length === 0
                ? <tr><td colSpan={6} className="text-center py-10 text-gray-400">No documents uploaded</td></tr>
                : documents.map((d) => (
                  <tr key={d.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 font-medium text-gray-800">{d.originalFileName}</td>
                    <td className="px-4 py-3 text-gray-600">{d.documentType?.replace(/_/g, ' ')}</td>
                    <td className="px-4 py-3">
                      <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${
                        d.status === 'APPROVED' ? 'bg-green-100 text-green-700' :
                        d.status === 'EXPIRED' ? 'bg-red-100 text-red-700' :
                        'bg-yellow-100 text-yellow-700'
                      }`}>{d.status}</span>
                    </td>
                    <td className="px-4 py-3 text-gray-600">
                      {d.expiryDate ? new Date(d.expiryDate).toLocaleDateString() : '—'}
                    </td>
                    <td className="px-4 py-3">
                      {d.aiAnalyzed
                        ? <span className={`font-bold ${d.aiRiskScore >= 50 ? 'text-red-600' : 'text-green-600'}`}>
                            {d.aiRiskScore?.toFixed(1)}
                          </span>
                        : <span className="text-gray-400 text-xs">Pending</span>
                      }
                    </td>
                    <td className="px-4 py-3 text-xs text-gray-400">{d.contentType}</td>
                  </tr>
                ))
              }
            </tbody>
          </table>
        </div>
      )}

      {/* Incidents Tab */}
      {activeTab === 'Incidents' && (
        <div className="space-y-4">
          <div className="flex justify-end">
            <button onClick={() => setShowIncModal(true)} className="btn-primary text-sm">
              + Report Incident
            </button>
          </div>
          <div className="card p-0 overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-gray-50 border-b">
                <tr>
                  {['Title', 'Severity', 'Status', 'Reported', ''].map((h) => (
                    <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase px-4 py-3">{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {incidents.length === 0
                  ? <tr><td colSpan={5} className="text-center py-10 text-gray-400">No incidents reported</td></tr>
                  : incidents.map((inc) => (
                    <tr key={inc.id} className="hover:bg-gray-50">
                      <td className="px-4 py-3 font-medium text-gray-800">{inc.title}</td>
                      <td className="px-4 py-3"><RiskBadge level={inc.severity} /></td>
                      <td className="px-4 py-3">
                        <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${
                          inc.status === 'RESOLVED' ? 'bg-green-100 text-green-700' :
                          inc.status === 'OPEN' ? 'bg-red-100 text-red-700' :
                          'bg-yellow-100 text-yellow-700'
                        }`}>{inc.status}</span>
                      </td>
                      <td className="px-4 py-3 text-gray-500">
                        {inc.reportedAt ? new Date(inc.reportedAt).toLocaleDateString() : '—'}
                      </td>
                      <td className="px-4 py-3">
                        {inc.status === 'OPEN' && (
                          <button onClick={() => handleResolve(inc.id)}
                            className="text-xs text-green-600 hover:text-green-800 font-medium">
                            Resolve
                          </button>
                        )}
                      </td>
                    </tr>
                  ))
                }
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* AI Assessment Tab */}
      {activeTab === 'AI Assessment' && (
        <div className="card space-y-4">
          <h3 className="font-semibold text-gray-800">AI Risk Assessment</h3>
          {vendor.riskScore != null ? (
            <>
              <div className="flex items-center gap-4">
                <div className={`text-5xl font-bold ${riskScoreColor}`}>
                  {vendor.riskScore.toFixed(1)}
                </div>
                <div>
                  <p className="text-gray-500 text-sm">Overall Risk Score</p>
                  <RiskBadge level={vendor.riskCategory} />
                </div>
              </div>
              {/* Risk score bar */}
              <div className="w-full bg-gray-200 rounded-full h-3">
                <div
                  className={`h-3 rounded-full transition-all ${
                    vendor.riskScore >= 75 ? 'bg-red-500' :
                    vendor.riskScore >= 50 ? 'bg-orange-500' :
                    vendor.riskScore >= 25 ? 'bg-yellow-500' : 'bg-green-500'
                  }`}
                  style={{ width: `${vendor.riskScore}%` }}
                />
              </div>
              <p className="text-sm text-gray-500">
                Last assessed: {vendor.lastAssessmentDate
                  ? new Date(vendor.lastAssessmentDate).toLocaleString()
                  : 'Unknown'}
              </p>
            </>
          ) : (
            <div className="text-center py-8">
              <p className="text-gray-400 mb-3">No AI assessment has been run yet for this vendor.</p>
              <p className="text-sm text-gray-500">Upload compliance documents to trigger AI analysis.</p>
            </div>
          )}
        </div>
      )}

      {/* Report incident modal */}
      {showIncModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md">
            <div className="flex items-center justify-between p-5 border-b">
              <h2 className="text-lg font-semibold">Report Incident</h2>
              <button onClick={() => setShowIncModal(false)} className="text-gray-400 hover:text-gray-600 text-2xl leading-none">&times;</button>
            </div>
            <form onSubmit={handleReportIncident} className="p-5 space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Title *</label>
                <input required value={incForm.title}
                  onChange={(e) => setIncForm({ ...incForm, title: e.target.value })}
                  className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500" />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description *</label>
                <textarea required rows={3} value={incForm.description}
                  onChange={(e) => setIncForm({ ...incForm, description: e.target.value })}
                  className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500" />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Severity *</label>
                <select value={incForm.severity}
                  onChange={(e) => setIncForm({ ...incForm, severity: e.target.value })}
                  className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500">
                  {['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'].map((s) => (
                    <option key={s} value={s}>{s}</option>
                  ))}
                </select>
              </div>
              <div className="flex justify-end gap-3 pt-1">
                <button type="button" onClick={() => setShowIncModal(false)} className="btn-secondary">Cancel</button>
                <button type="submit" disabled={incSaving} className="btn-primary disabled:opacity-50">
                  {incSaving ? 'Reporting…' : 'Report Incident'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
