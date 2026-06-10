import request from './request'

export const login = (data) => request.post('/login', data)

export const getAccounts = (params) => request.get('/accounts', { params })
export const createAccount = (data) => request.post('/accounts', data)
export const updateAccount = (id, data) => request.put(`/accounts/${id}`, data)
export const deleteAccount = (id) => request.delete(`/accounts/${id}`)

export const deposit = (data) => request.post('/transactions/deposit', data)
export const withdraw = (data) => request.post('/transactions/withdraw', data)
export const getTransactions = (accountNo) => request.get('/transactions', { params: { accountNo } })

export const getLoans = (params) => request.get('/loans', { params })
export const applyLoan = (data) => request.post('/loans', data)
export const repayLoan = (loanId) => request.post(`/loans/${loanId}/repay`)
export const updateLoanStatus = (loanId, repayStatus) => request.patch(`/loans/${loanId}/status`, { repayStatus })
export const updateLoanAuditStatus = (loanId, data) => request.patch(`/loans/${loanId}/audit-status`, data)

export const generateCreditAssessment = (data) => request.post('/credit-assessments/generate', data)
export const getLatestCreditAssessment = (accountId) => request.get('/credit-assessments/latest', { params: { accountId } })

export const getSummary = () => request.get('/dashboard/summary')
export const getMonthlyTransaction = () => request.get('/dashboard/monthlyTransaction')
export const getDepositLoan = () => request.get('/dashboard/depositLoan')
export const getCreditLevelDistribution = () => request.get('/dashboard/creditLevelDistribution')
export const getLoanAuditStatus = () => request.get('/dashboard/loanAuditStatus')

export const getOperationLogs = (params) => request.get('/operation-logs', { params })

export const exportTransactions = (params) => {
  return request.get('/transaction/export', {
    params,
    responseType: 'blob'
  })
}
