// A slow or broken network for NetworkPerformanceTest: forwards port 18080 to the Firestore emulator (8080) with a
// delay and a bandwidth limit. GET http://127.0.0.1:18081/<profile> switches: fast, 4g, 3g, slow or offline.
//   node slow-network.js
//   adb reverse tcp:8080 tcp:18080 ; adb reverse tcp:18081 tcp:18081
const net = require('net');
const http = require('http');
// One-way delay in ms and bytes per second.
const PROFILES = {
  fast: { delay: 0, rate: Infinity },
  '4g': { delay: 35, rate: 1125000 }, // 70 ms round trip, 9 Mbit/s
  '3g': { delay: 150, rate: 200000 }, // 300 ms round trip, 1.6 Mbit/s
  slow: { delay: 400, rate: 30000 }, // 800 ms round trip, 240 kbit/s
  offline: null,
};
let now = 'fast';
const open = new Set();

function pipe(from, to) {
  let free = 0;
  from.on('data', (chunk) => {
    const p = PROFILES[now];
    if (!p) return;
    free = Math.max(free, Date.now()) + (p.rate === Infinity ? 0 : (chunk.length / p.rate) * 1000);
    const wait = free + p.delay - Date.now();
    if (wait <= 0) to.write(chunk);
    else setTimeout(() => to.destroyed || to.write(chunk), wait);
  });
}

net.createServer((client) => {
  if (!PROFILES[now]) return client.destroy();
  const server = net.connect(8080, '127.0.0.1');
  for (const s of [client, server]) {
    s.setNoDelay(true);
    open.add(s);
    s.on('error', () => {});
    s.on('close', () => { open.delete(s); client.destroy(); server.destroy(); });
  }
  pipe(client, server);
  pipe(server, client);
}).listen(18080);

http.createServer((req, res) => {
  const wanted = req.url.slice(1);
  if (!(wanted in PROFILES)) { res.statusCode = 404; return res.end(); }
  now = wanted;
  for (const s of open) s.destroy(); // every profile starts with new connections
  console.log(new Date().toISOString(), now);
  res.end(now);
}).listen(18081, () => console.log('ready'));
