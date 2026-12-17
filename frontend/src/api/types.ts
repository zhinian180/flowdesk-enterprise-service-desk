// MySQL BIGINT identifiers are serialized as decimal strings by the API.
// JavaScript numbers cannot safely represent every 64-bit integer.
export interface User { id: string; username: string; displayName: string; email?: string; role: 'ADMIN' | 'AGENT' | 'REQUESTER'; enabled?: boolean }
export interface Ticket {
  id: string; ticketNo: string; subject: string; description: string; category: string; priority: string; status: string;
  requesterId: string; requesterName: string; assigneeId?: string; assigneeName?: string;
  responseDueAt?: string; resolveDueAt?: string; firstRespondedAt?: string; resolvedAt?: string; createdAt: string; updatedAt: string;
  responseBreached: boolean; resolutionBreached: boolean
}
export interface Page<T> { records: T[]; total: number; page: number; size: number; pages: number }
export interface Comment { id: string; authorId: string; authorName: string; content: string; internalNote: boolean; createdAt: string }
export interface History { id: string; operatorId: string; operatorName: string; action: string; fromStatus?: string; toStatus?: string; detail?: string; createdAt: string }
export interface Worklog { id: string; userId: string; userName: string; minutes: number; description: string; createdAt: string }
export interface TicketDetail { ticket: Ticket; comments: Comment[]; history: History[]; worklogs: Worklog[] }
export interface Article { id: string; title: string; category: string; content: string; tags?: string; published: boolean; authorId: string; updatedAt: string }
export interface Dashboard {
  total: number; open: number; inProgress: number; resolved: number; closed: number; responseBreaches: number; resolutionBreaches: number;
  statusDistribution: Record<string, number>; createdTrend: { date: string; count: number }[]; priorityDistribution: { priority: string; count: number }[]
}
export interface Notification { id: string; title: string; content: string; read: boolean; createdAt: string }
