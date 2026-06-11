import React, { useEffect, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { vendorApi } from '../api/vendors';
import RiskBadge from '../components/RiskBadge';

const RISK_CATEGORIES = ['ALL', 'CRITICAL', 'HIGH', 'MEDIUM', 'LOW'];
const STATUSES = ['ACTIVE', 'UNDER_REVIEW', 'SUSPENDED', 'OFFBOARDED'];

const emptyForm = {
  name: '', registrationNumber: '', country: '', industry: '',
  website: '', description: '', riskCategory: 'MEDIUM',
  primaryContactName: '', primaryContactEmail: '', primaryContactPhone: '',
};

export default function VendorsPage() {
  const navigate = useNavigate();
  const [vendors, setVendors]       = useState([]);
  const [total, setTotal]           = useState(0);
  const [page, setPage]             = useState(0);
  const [loading, setLoading]       = useState(true);
  const [search, setSearch]         = useState('');
  const [filterRisk, setFilterRisk] = useState('ALL');
  const [showModal, setShowModal]   = useState(false);
  const [form, setForm]             = useState(emptyForm);
  const [saving, setSaving]         = useState(false);
  const [error, setError]           = useState('');

  const pageSize = 10;

  const load = useCallback(async () => {
    setLoading(true);
    try {
      let res;
      if (search.trim()) {
        res = await vendorApi.search(search, { page, size: pageSize });
      } else if (filterRisk !== 'ALL') {
        res = await vendorApi.getByRiskCategory(filterRisk, { page, size: pageSize });
      } else {
        res = await vendorApi.getAll({ page, size: pageSize, sort: 'createdAt,desc' });
      }
      setVendors(res.data.content || []);
      setTotal(res.data.totalElements || 0);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  }, [search, filterRisk, page]);

  useEffect(() => { load(); }, [load]);

  const handleCreate = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      await vendorApi.create(form);
      setShowModal(false);
      setForm(emptyForm);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create vendor');
    } finally {
      setSaving(false);
    }
  };

  const riskColor = (r) => ({
    CRITICAL: 'text-red-600', HIGH: 'text-orange-500',
    MEDIUM: 'text-yellow-600', LOW: 'text-green-600',
  }[r] || 'text-gray-600');

  return (
    <div className="p-6 space-y-5">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Vendors</h1>
          <p className="text-gray-500 text-sm">{total} total vendors</p>
        </div>
        <button onClick={() => setShowModal(true)} className="btn-primary">
          + Onboard Vendor
        </button>
      </div>

      {/* Filters */}
      <div className="flex flex-wrap gap-3">
        <input
          type="text"
          placeholder="Search vendors…"
          value={search}
          onChange={(e) => { setSearch(e.target.value); setPage(0); }}
          className="border border-gray-300 rounded-lg px-3 py-2 text-sm w-64 focus:outline-none focus:ring-2 focus:ring-primary-500"
        />
        <div className="flex gap-2">
          {RISK_CATEGORIES.map((r) => (
            <button
              key={r}
              onClick={() => { setFilterRisk(r); setPage(0); }}
              className={`text-xs px-3 py-1.5 rounded-full border font-medium transition-colors ${
                filterRisk === r
                  ? 'bg-primary-600 text-white border-primary-600'
                  : 'bg-white text-gray-600 border-gray-300 hover:border-gray-400'
              }`}
            >
              {r}
            </button>
          ))}
        </div>
      </div>

      {/* Table */}
      <div className="card p-0 overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 border-b border-gray-200">
            <tr>
              {['Vendor', 'Industry', 'Country', 'Risk Category', 'Risk Score', 'Status', 'Incidents', ''].map((h) => (
                <th key={h} className="text-left text-xs font-medium text-gray-500 uppercase px-4 py-3">{h}</th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-100">
            {loading ? (
              <tr><td colSpan={8} className="text-center py-12 text-gray-400">Loading…</td></tr>
            ) : vendors.length === 0 ? (
              <tr><td colSpan={8} className="text-center py-12 text-gray-400">No vendors found</td></tr>
            ) : vendors.map((v) => (
              <tr key={v.id} className="hover:bg-gray-50 transition-colors">
                <td className="px-4 py-3">
                  <p className="font-medium text-gray-900">{v.name}</p>
                  <p className="text-xs text-gray-400">{v.registrationNumber}</p>
                </td>
                <td className="px-4 py-3 text-gray-600">{v.industry || '—'}</td>
                <td className="px-4 py-3 text-gray-600">{v.country || '—'}</td>
                <td className="px-4 py-3"><RiskBadge level={v.riskCategory} /></td>
                <td className={`px-4 py-3 font-bold ${riskColor(v.riskCategory)}`}>
                  {v.riskScore != null ? v.riskScore.toFixed(1) : '—'}
                </td>
                <td className="px-4 py-3">
                  <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${
                    v.status === 'ACTIVE' ? 'bg-green-100 text-green-700' :
                    v.status === 'SUSPENDED' ? 'bg-red-100 text-red-700' :
                    'bg-gray-100 text-gray-600'
                  }`}>{v.status}</span>
                </td>
                <td className="px-4 py-3 text-gray-600">{v.incidentCount ?? 0}</td>
                <td className="px-4 py-3">
                  <button
                    onClick={() => navigate(`/vendors/${v.id}`)}
                    className="text-primary-600 hover:text-primary-800 text-xs font-medium"
                  >
                    View →
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        {/* Pagination */}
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

      {/* Create vendor modal */}
      {showModal && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
          <div className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[90vh] overflow-y-auto">
            <div className="flex items-center justify-between p-6 border-b">
              <h2 className="text-lg font-semibold">Onboard New Vendor</h2>
              <button onClick={() => setShowModal(false)} className="text-gray-400 hover:text-gray-600 text-2xl leading-none">&times;</button>
            </div>
            <form onSubmit={handleCreate} className="p-6 space-y-4">
              {error && <div className="bg-red-50 border border-red-200 text-red-700 text-sm rounded-lg p-3">{error}</div>}

              <div className="grid grid-cols-2 gap-4">
                {[
                  ['name', 'Vendor Name *', 'text', true],
                  ['registrationNumber', 'Registration Number *', 'text', true],
                  ['country', 'Country *', 'text', true],
                  ['industry', 'Industry *', 'text', true],
                  ['website', 'Website', 'url', false],
                  ['primaryContactName', 'Primary Contact Name', 'text', false],
                  ['primaryContactEmail', 'Primary Contact Email', 'email', false],
                  ['primaryContactPhone', 'Primary Contact Phone', 'tel', false],
                ].map(([key, label, type, required]) => (
                  <div key={key}>
                    <label className="block text-sm font-medium text-gray-700 mb-1">{label}</label>
                    <input
                      type={type}
                      required={required}
                      value={form[key]}
                      onChange={(e) => setForm({ ...form, [key]: e.target.value })}
                      className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500"
                    />
                  </div>
                ))}
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Risk Category *</label>
                <select
                  value={form.riskCategory}
                  onChange={(e) => setForm({ ...form, riskCategory: e.target.value })}
                  className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500"
                >
                  {['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'].map((r) => (
                    <option key={r} value={r}>{r}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea
                  rows={3}
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                  className="w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary-500"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button type="button" onClick={() => setShowModal(false)} className="btn-secondary">Cancel</button>
                <button type="submit" disabled={saving} className="btn-primary disabled:opacity-50">
                  {saving ? 'Saving…' : 'Onboard Vendor'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
