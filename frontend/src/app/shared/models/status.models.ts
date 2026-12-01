/** `GET /servers/{server}/status`. */
export interface ServerStatus {
  server: string;
  name: string;
  healthy: boolean;
  maintenances: StatusIssue[];
  incidents: StatusIssue[];
}

export interface StatusIssue {
  id: number;
  /** Maintenance status or incident severity. */
  status: string | null;
  title: string | null;
  message: string | null;
  /** ISO-8601. */
  createdAt: string | null;
  updatedAt: string | null;
}
