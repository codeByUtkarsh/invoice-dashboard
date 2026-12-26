/** The browser only talks to this app; /api is forwarded to Spring Boot, so no CORS setup is needed.
 *  API_URL is read at build time. */
export default {
  turbopack: { root: import.meta.dirname },
  async rewrites() {
    return [{ source: "/api/:path*", destination: `${process.env.API_URL ?? "http://localhost:8080"}/api/:path*` }];
  },
};
