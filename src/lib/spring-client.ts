import { NextResponse } from 'next/server';

interface SpringForwardOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';
  userId?: string;
  role?: string;
  body?: unknown;
}

/**
 * Forwards an authenticated Next.js API request to the Spring Boot service when
 * SPRING_BOOT_URL is configured. Returns null if Spring Boot is not configured
 * or unreachable so callers can fall back to the local Prisma implementation.
 */
export async function forwardToSpring(
  path: string,
  options: SpringForwardOptions = {}
): Promise<NextResponse | null> {
  const baseUrl = process.env.SPRING_BOOT_URL?.replace(/\/+$/, '');
  if (!baseUrl) {
    return null;
  }

  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  };

  if (options.userId) {
    headers['X-User-Id'] = options.userId;
  }
  if (options.role) {
    headers['X-User-Role'] = options.role;
  }
  if (process.env.SPRING_INTERNAL_SECRET) {
    headers['X-Internal-Key'] = process.env.SPRING_INTERNAL_SECRET;
  }

  try {
    const response = await fetch(`${baseUrl}${path}`, {
      method: options.method ?? 'GET',
      headers,
      body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
      cache: 'no-store',
    });

    const text = await response.text();
    const data = text ? JSON.parse(text) : {};
    return NextResponse.json(data, { status: response.status });
  } catch (error) {
    console.warn(`[spring-client] Spring Boot unreachable for ${path}, falling back to Prisma:`, error);
    return null;
  }
}
