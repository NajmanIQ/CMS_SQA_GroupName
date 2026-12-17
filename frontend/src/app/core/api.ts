import { HttpErrorResponse } from '@angular/common/http';

/** Address of the Spring Boot backend. */
export const API_URL = 'http://localhost:8080/api';

export interface ParsedError {
  status: number;
  message: string;
  fieldErrors: Record<string, string>;
}

/**
 * Turns a failed HTTP call into something the pages can show.
 * The backend replies with { error, message, fieldErrors? }.
 */
export function parseError(err: unknown): ParsedError {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return {
        status: 0,
        message: 'Cannot reach the server. Is the backend running on port 8080?',
        fieldErrors: {},
      };
    }
    const body = err.error as { message?: string; fieldErrors?: Record<string, string> } | null;
    return {
      status: err.status,
      message: body?.message ?? `Request failed (${err.status})`,
      fieldErrors: body?.fieldErrors ?? {},
    };
  }
  return { status: -1, message: 'Something unexpected went wrong', fieldErrors: {} };
}
