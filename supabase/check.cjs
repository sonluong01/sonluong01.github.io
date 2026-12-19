// Kiểm tra chỉ đọc. Không dùng tài khoản hay in khóa ra màn hình.
global.window = {};
require('../config.js');
const {url,anonKey} = window.SUPABASE_CFG;
const columns = 'user_id,book_id,chapter,ratio,read_chapters,reset_at,updated_at';
async function check() {
  const api = new URL(url);
  if (api.protocol !== 'https:' || !anonKey || anonKey.startsWith('sb_secret_')) {
    throw new Error('Cần URL HTTPS và khóa công khai.');
  }
  console.log('Máy chủ',api.hostname);
  const get = path => fetch(new URL(path, api), {
    headers: {apikey: anonKey}, redirect: 'error', signal: AbortSignal.timeout(10000)
  });
  const auth = await get('/auth/v1/settings');
  if (!auth.ok) throw new Error('Không truy cập được Auth, HTTP ' + auth.status);
  if (!(await auth.json()).external?.email) throw new Error('Chưa bật đăng nhập email.');
  console.log('Đăng nhập email đã bật.');
  const table = await get('/rest/v1/reading_progress?select=' + columns + '&limit=0');
  if ([401,403].includes(table.status)) {
    console.log('Không thể kiểm tra bảng bằng quyền ẩn danh. Hãy kiểm tra sau khi đăng nhập.');
    return;
  }
  if (!table.ok || !Array.isArray(await table.json())) throw new Error('Kiểm tra reading_progress thất bại, HTTP ' + table.status);
  console.log('API nhận đủ các cột tiến độ. Chưa thử ghi.');
}
check().catch(error => {
  console.error(error.cause?.code || error.message);
  process.exitCode = 1;
});
