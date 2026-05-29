use std::env;
use std::ffi::OsStr;
use std::fs;
use std::net::TcpStream;
#[cfg(target_os = "windows")]
use std::os::windows::ffi::OsStrExt;
#[cfg(target_os = "windows")]
use std::os::windows::process::CommandExt;
use std::path::PathBuf;
use std::process::{Child, Stdio};
use std::sync::{Arc, Mutex};
use std::thread;
use std::time::Duration;
use tauri::Manager;
use url::Url;

type BackendProcess = Arc<Mutex<Option<Child>>>;

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    let backend_process: BackendProcess = Arc::new(Mutex::new(None));
    let backend_process_for_exit = backend_process.clone();

    let app = tauri::Builder::default()
        .plugin(tauri_plugin_dialog::init())
        .manage(backend_process.clone())
        .setup(move |app| {
            let resource_dir = app
                .path()
                .resource_dir()
                .expect("Failed to get resource dir");
            let resource_dir = strip_extended_path_prefix(&resource_dir);
            let jar_path = resource_dir.join("resources").join("sparrow-backend.jar");

            // Ensure Sparrow home directories
            let user_home = env::var("USERPROFILE")
                .or_else(|_| env::var("HOME"))
                .unwrap_or_default();
            let sparrow_home = PathBuf::from(&user_home).join(".sparrow");
            for dir in &["data", "apks", "temp"] {
                let p = sparrow_home.join(dir);
                if !p.exists() {
                    let _ = fs::create_dir_all(&p);
                }
            }

            // Check JAR exists
            if !jar_path.exists() {
                show_error_dialog(&format!("Backend JAR not found at:\n{}", jar_path.display()));
                return Ok(());
            }

            // Find Java
            let java_cmd = find_java(&resource_dir);
            if java_cmd.is_none() {
                show_error_dialog("Java runtime not found!");
                return Ok(());
            }

            // Show loading page immediately
            let window = app.get_webview_window("main").expect("Main window not found");
            let _ = window.eval(LOADING_PAGE_JS);

            // Start backend + poll in background
            let jar_clone = jar_path.clone();
            let res_dir_clone = resource_dir.clone();
            let bp = backend_process.clone();
            let win = window.clone();
            thread::spawn(move || {
                start_backend(&jar_clone, &res_dir_clone, &bp);

                // Poll until backend is ready
                let start = std::time::Instant::now();
                loop {
                    if TcpStream::connect_timeout(
                        &"127.0.0.1:8195".parse().unwrap(),
                        Duration::from_millis(200),
                    ).is_ok() {
                        thread::sleep(Duration::from_millis(500));
                        let _ = win.eval("if(window.onSparrowReady)window.onSparrowReady();");
                        thread::sleep(Duration::from_millis(200));
                        let _ = win.navigate(Url::parse("http://localhost:8195").unwrap());
                        break;
                    }
                    if start.elapsed() > Duration::from_secs(60) {
                        let _ = win.eval("document.getElementById('status').textContent='启动失败';");
                        break;
                    }
                    thread::sleep(Duration::from_millis(300));
                }
            });

            Ok(())
        })
        .build(tauri::generate_context!())
        .expect("error while building tauri application");

    app.run(move |_app_handle, event| {
        if let tauri::RunEvent::Exit = event {
            if let Ok(mut guard) = backend_process_for_exit.lock() {
                if let Some(mut child) = guard.take() {
                    let _ = child.kill();
                    let _ = child.wait();
                }
            }
        }
    });
}

const LOADING_PAGE_JS: &str = r#"
document.open();
document.write(`<!DOCTYPE html>
<html><head><meta charset="UTF-8">
<style>
*{margin:0;padding:0;box-sizing:border-box}
body{font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',sans-serif;background:#f5f7fa;display:flex;justify-content:center;align-items:center;height:100vh;overflow:hidden}
.c{text-align:center;animation:fi .5s ease}
@keyframes fi{from{opacity:0;transform:translateY(20px)}to{opacity:1;transform:translateY(0)}}
.logo{width:80px;height:80px;margin:0 auto 24px;background:linear-gradient(135deg,#4facfe,#00f2fe);border-radius:20px;display:flex;align-items:center;justify-content:center;font-size:40px;box-shadow:0 8px 32px rgba(79,172,254,.3)}
h1{font-size:28px;font-weight:700;color:#1a1a2e;margin-bottom:8px}
.sub{font-size:14px;color:#8892a4;margin-bottom:40px}
.bar{width:200px;height:3px;background:#e2e8f0;border-radius:3px;margin:0 auto;overflow:hidden}
.fill{height:100%;width:0;background:linear-gradient(90deg,#4facfe,#00f2fe);border-radius:3px;transition:width .3s}
.st{margin-top:16px;font-size:13px;color:#8892a4}
</style></head><body>
<div class="c"><div class="logo">🐦</div><h1>Sparrow</h1><p class="sub">APK Channel Package Manager</p>
<div class="bar"><div class="fill" id="p"></div></div><p class="st" id="status">正在启动服务...</p></div>
<script>
var p=0,t=setInterval(function(){p+=(95-p)*.05;document.getElementById('p').style.width=p+'%'},100);
window.onSparrowReady=function(){clearInterval(t);document.getElementById('p').style.width='100%';document.getElementById('status').textContent='启动完成'};
</script></body></html>`);
document.close();
"#;

fn strip_extended_path_prefix(path: &std::path::Path) -> std::path::PathBuf {
    let s = path.to_string_lossy();
    if s.starts_with(r"\\?\") {
        std::path::PathBuf::from(&s[4..])
    } else {
        path.to_path_buf()
    }
}

#[cfg(target_os = "windows")]
fn show_error_dialog(message: &str) {
    #[link(name = "user32")]
    extern "system" {
        fn MessageBoxW(hwnd: *mut std::ffi::c_void, text: *const u16, caption: *const u16, flags: u32) -> i32;
    }
    let text: Vec<u16> = OsStr::new(message).encode_wide().chain(std::iter::once(0)).collect();
    let caption: Vec<u16> = OsStr::new("Sparrow").encode_wide().chain(std::iter::once(0)).collect();
    unsafe { MessageBoxW(std::ptr::null_mut(), text.as_ptr(), caption.as_ptr(), 0x10); }
}

#[cfg(not(target_os = "windows"))]
fn show_error_dialog(message: &str) {
    eprintln!("[Sparrow] ERROR: {}", message);
}

fn start_backend(jar_path: &std::path::Path, resource_dir: &std::path::Path, backend_process: &BackendProcess) {
    // Only kill if port 8195 is in use
    #[cfg(target_os = "windows")]
    {
        if TcpStream::connect_timeout(&"127.0.0.1:8195".parse().unwrap(), Duration::from_millis(200)).is_ok() {
            use std::process::Command;
            if let Ok(mut g) = backend_process.lock() {
                if let Some(mut c) = g.take() { let _ = c.kill(); let _ = c.wait(); }
            }
            let _ = Command::new("taskkill").args(["/F", "/IM", "java.exe"]).output();
            for _ in 0..20 {
                if TcpStream::connect_timeout(&"127.0.0.1:8195".parse().unwrap(), Duration::from_millis(100)).is_err() {
                    break;
                }
                thread::sleep(Duration::from_millis(200));
            }
        }
    }

    let java_cmd = match find_java(resource_dir) {
        Some(p) => p,
        None => { eprintln!("[Sparrow] No Java"); return; }
    };

    let user_home = env::var("USERPROFILE").or_else(|_| env::var("HOME")).unwrap_or_default();
    let sparrow_home = PathBuf::from(&user_home).join(".sparrow");
    if !sparrow_home.exists() { let _ = fs::create_dir_all(&sparrow_home); }

    let log_file = fs::OpenOptions::new().create(true).write(true).truncate(true)
        .open(sparrow_home.join("backend.log"));
    let (out, err) = match &log_file {
        Ok(f) => (Stdio::from(f.try_clone().unwrap()), Stdio::from(f.try_clone().unwrap())),
        Err(_) => (Stdio::null(), Stdio::null()),
    };

    let mut cmd = std::process::Command::new(&java_cmd);
    #[cfg(target_os = "windows")]
    cmd.creation_flags(0x08000000);
    cmd.arg(format!("-Djava.io.tmpdir={}", sparrow_home.display()))
        .arg("-jar").arg(jar_path).arg("--server.port=8195")
        .stdin(Stdio::null()).stdout(out).stderr(err);
    cmd.current_dir(&sparrow_home);

    if let Ok(child) = cmd.spawn() {
        if let Ok(mut g) = backend_process.lock() { *g = Some(child); }
    }
}

fn find_java(resource_dir: &std::path::Path) -> Option<String> {
    let paths = [
        resource_dir.join("resources").join("jre").join("bin").join("java.exe"),
    ];
    for p in &paths {
        if p.exists() { return Some(p.to_string_lossy().to_string()); }
    }
    if let Ok(exe) = env::current_exe() {
        if let Some(d) = exe.parent() {
            if let Some(pp) = d.parent() {
                let a = pp.join("jre").join("bin").join("java.exe");
                if a.exists() { return Some(a.to_string_lossy().to_string()); }
            }
        }
    }
    if let Ok(jh) = env::var("JAVA_HOME") {
        let j = PathBuf::from(&jh).join("bin").join("java.exe");
        if j.exists() { return Some(j.to_string_lossy().to_string()); }
    }
    if std::process::Command::new("java.exe").arg("-version").stdin(Stdio::null()).stdout(Stdio::null()).stderr(Stdio::null()).status().ok()?.success() {
        return Some("java.exe".to_string());
    }
    None
}
