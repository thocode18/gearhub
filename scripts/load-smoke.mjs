// Small, read-only local load smoke test. No account, order, or provider traffic.
const base = process.argv[2] ?? 'http://127.0.0.1:5173';
const target = new URL(base);
if (!['localhost', '127.0.0.1', '[::1]'].includes(target.hostname)) {
  throw new Error('This exercise only targets a local GearHub instance.');
}
const samples = [];
let failures = 0;
await Promise.all(Array.from({ length: 5 }, async () => {
  for (let i = 0; i < 20; i++) {
    const start = performance.now();
    try {
      const path = i % 2 ? '/api/v1/products' : '/api/v1/search?q=keychron';
      const response = await fetch(new URL(path, base), { signal: AbortSignal.timeout(10000) });
      const body = await response.json();
      if (!response.ok || !Array.isArray(body.items)) failures++;
    } catch { failures++; }
    samples.push(performance.now() - start);
  }
}));
samples.sort((a, b) => a - b);
const percentile = p => Math.round(samples[Math.ceil(samples.length * p) - 1]);
console.log(JSON.stringify({ workers: 5, requests: samples.length, failures,
  p50_ms: percentile(.5), p95_ms: percentile(.95), max_ms: percentile(1) }, null, 2));
if (failures) process.exitCode = 1;
