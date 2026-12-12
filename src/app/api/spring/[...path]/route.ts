import { NextResponse } from 'next/server';
import { auth } from '@/auth';
import { forwardToSpring } from '@/lib/spring-client';

async function handleProxy(
  request: Request,
  context: { params: Promise<{ path: string[] }> },
  method: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
) {
  const { path } = await context.params;
  const targetPath = `/api/spring/${path.join('/')}`;

  // Allow unauthenticated health checks
  if (targetPath === '/api/spring/health') {
    const res = await forwardToSpring(targetPath, { method: 'GET' });
    return res ?? NextResponse.json({ status: 'DOWN', message: 'Spring Boot service not running' }, { status: 503 });
  }

  const session = await auth();
  if (!session?.user) {
    return NextResponse.json({ message: 'Unauthorized' }, { status: 401 });
  }

  let body: unknown = undefined;
  if (method !== 'GET' && method !== 'DELETE') {
    try {
      body = await request.json();
    } catch {
      body = undefined;
    }
  }

  const res = await forwardToSpring(targetPath, {
    method,
    userId: session.user.id,
    role: session.user.role,
    body,
  });

  if (!res) {
    return NextResponse.json(
      { message: 'Spring Boot service is not configured or unreachable (check SPRING_BOOT_URL)' },
      { status: 503 }
    );
  }

  return res;
}

export async function GET(request: Request, context: { params: Promise<{ path: string[] }> }) {
  return handleProxy(request, context, 'GET');
}

export async function POST(request: Request, context: { params: Promise<{ path: string[] }> }) {
  return handleProxy(request, context, 'POST');
}

export async function PUT(request: Request, context: { params: Promise<{ path: string[] }> }) {
  return handleProxy(request, context, 'PUT');
}

export async function PATCH(request: Request, context: { params: Promise<{ path: string[] }> }) {
  return handleProxy(request, context, 'PATCH');
}

export async function DELETE(request: Request, context: { params: Promise<{ path: string[] }> }) {
  return handleProxy(request, context, 'DELETE');
}
