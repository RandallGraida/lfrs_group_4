import { describe, expect, it } from 'vitest';
import { routes } from './app.routes';

describe('app routes', () => {
  it('redirects the empty path to login', () => {
    expect(routes[0]).toMatchObject({
      path: '',
      pathMatch: 'full',
      redirectTo: 'login',
    });
  });

  it('exposes login and signup before the admin shell', () => {
    expect(routes[1]).toMatchObject({
      path: 'login',
    });

    expect(routes[2]).toMatchObject({
      path: 'signup',
    });

    expect(routes[3]).toMatchObject({
      path: '',
    });
  });
});
