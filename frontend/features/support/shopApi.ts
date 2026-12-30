import type { Page, Route } from '@playwright/test';
import type {
  ErrorResponse,
  ItemDTO,
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  RegisterResponse,
  ValidateResponse,
} from '../../src/types/api';

/** Never resolves in DNS, so a request that escapes the stubs cannot reach a real backend. */
export const API_URL = 'http://api.shop.test';

type Account = { userId: number; username: string; password: string };

const CREATED_AT = '2026-01-01T10:00:00Z';
const EXPIRES_AT = '2099-01-01T10:00:00Z';

/**
 * In-memory stand-in for the API gateway. It mirrors the real contracts:
 * Auth/Items response bodies and RFC 9457 Problem Details for errors.
 */
export class ShopApi {
  items: ItemDTO[] = [];
  readonly unexpectedRequests: string[] = [];
  private readonly accounts = new Map<string, Account>();
  private readonly tokens = new Map<string, Account>();

  async install(page: Page): Promise<void> {
    // Playwright uses the last registered matching route, so the catch-all goes first.
    await page.route(`${API_URL}/**`, (route) => {
      this.unexpectedRequests.push(`${route.request().method()} ${route.request().url()}`);
      return route.abort();
    });
    // Web fonts are cosmetic; aborting them keeps the tests offline.
    await page.route(/^https:\/\/fonts\.(googleapis|gstatic)\.com\//, (route) => route.abort());
    await page.route(`${API_URL}/auth/login`, (route) => this.login(route));
    await page.route(`${API_URL}/auth/register`, (route) => this.register(route));
    await page.route(`${API_URL}/auth/validate`, (route) => this.validate(route));
    await page.route(`${API_URL}/items`, (route) => this.listItems(route));
    await page.route(`${API_URL}/items/*`, (route) => this.getItem(route));
  }

  addAccount(username: string, password: string): Account {
    const account = { userId: this.accounts.size + 1, username, password };
    this.accounts.set(username, account);
    return account;
  }

  issueToken(account: Account): string {
    const token = `test-token-${account.userId}`;
    this.tokens.set(token, account);
    return token;
  }

  expireSessions(): void {
    this.tokens.clear();
  }

  itemNamed(name: string): ItemDTO {
    const item = this.items.find((candidate) => candidate.name === name);
    if (!item) {
      throw new Error(`The scenario does not sell "${name}"`);
    }
    return item;
  }

  private login(route: Route) {
    const { username, password } = route.request().postDataJSON() as LoginRequest;
    const account = this.accounts.get(username);
    if (!account || account.password !== password) {
      return problem(route, 401, 'invalid-username-or-password', 'Unauthorized', 'Invalid username or password');
    }
    return json<LoginResponse>(route, 200, {
      token: this.issueToken(account),
      userId: account.userId,
      username: account.username,
      createdAt: CREATED_AT,
      expiresAt: EXPIRES_AT,
      tokenType: 'Bearer',
      expiresIn: 3600,
    });
  }

  private register(route: Route) {
    const { username, password } = route.request().postDataJSON() as RegisterRequest;
    const account = this.addAccount(username, password);
    return json<RegisterResponse>(route, 201, {
      userId: account.userId,
      username,
      createdAt: CREATED_AT,
      updatedAt: CREATED_AT,
    });
  }

  private validate(route: Route) {
    const account = this.accountOf(route);
    return json<Partial<ValidateResponse>>(
      route,
      200,
      account
        ? { valid: true, userId: account.userId, username: account.username, createdAt: CREATED_AT, expiresAt: EXPIRES_AT }
        : { valid: false },
    );
  }

  private listItems(route: Route) {
    if (!this.accountOf(route)) {
      return unauthorized(route);
    }
    return json<ItemDTO[]>(route, 200, this.items);
  }

  private getItem(route: Route) {
    if (!this.accountOf(route)) {
      return unauthorized(route);
    }
    const id = new URL(route.request().url()).pathname.split('/').pop();
    const item = this.items.find((candidate) => candidate.id === id);
    if (!item) {
      this.unexpectedRequests.push(`GET unknown item ${id}`);
      return route.abort();
    }
    return json<ItemDTO>(route, 200, item);
  }

  private accountOf(route: Route): Account | undefined {
    const header = route.request().headers()['authorization'] ?? '';
    return this.tokens.get(header.replace(/^Bearer /, ''));
  }
}

// The app and the API are on different origins, so responses need the CORS header.
const headers = { 'Access-Control-Allow-Origin': '*' };

function json<T>(route: Route, status: number, body: T) {
  return route.fulfill({ status, headers, json: body });
}

function problem(route: Route, status: number, type: string, title: string, detail: string) {
  return json<ErrorResponse>(route, status, {
    type: `https://api.onlineshop.com/errors/${type}`,
    title,
    status,
    detail,
    instance: new URL(route.request().url()).pathname,
  });
}

function unauthorized(route: Route) {
  return problem(route, 401, 'unauthorized', 'Unauthorized', 'Invalid or expired token');
}
