use std::{env, fs, path::{Path, PathBuf}, process::{Command, ExitCode}};

struct App { name: String, language: String, entry: PathBuf }
fn load(path: &Path) -> Result<App, String> {
 let text=fs::read_to_string(path).map_err(|e| format!("read descriptor: {e}"))?;
 let (mut name,mut language,mut entry)=(None,None,None);
 for (i,line) in text.lines().enumerate() {
  let line=line.trim(); if line.is_empty() || line.starts_with('#') || line.starts_with("//") {continue;}
  let (k,v)=line.split_once('=').ok_or_else(||format!("line {}: expected key = value",i+1))?;
  let v=v.trim().trim_matches('"').to_string();
  match k.trim().to_lowercase().as_str(){"name"=>name=Some(v),"language"=>language=Some(v.to_lowercase()),"entry"=>entry=Some(v),_=>eprintln!("Ignoring descriptor key: {}",k.trim())}
 }
 let entry=path.parent().unwrap_or(Path::new(".")).join(entry.ok_or("missing entry")?);
 if !entry.is_file(){return Err(format!("entry not found: {}",entry.display()));}
 Ok(App{name:name.unwrap_or_else(||entry.file_stem().unwrap_or_default().to_string_lossy().into_owned()),language:language.ok_or("missing language")?,entry})
}
fn run()->Result<(),String>{
 let p=env::args_os().nth(1).ok_or("Usage: rustite <app.rustite.html>")?;
 let p=PathBuf::from(p); let app=load(&p)?; let entry=app.entry.to_string_lossy().to_string();
 let (program,args):(&str,Vec<String>)=match app.language.as_str(){
  "python"|"python3"=>("python3",vec![entry]),
  "cpp"|"c++"=>{let out=app.entry.with_extension(if cfg!(windows){"exe"}else{"rustite-app"});let s=Command::new("c++").arg(&app.entry).arg("-std=c++17").arg("-O2").arg("-o").arg(&out).status().map_err(|e|format!("c++ unavailable: {e}"))?;if !s.success(){return Err("C++ compile failed".into())}(out.to_str().ok_or("invalid output path")?,vec![])},
  "rust"=>{let out=app.entry.with_extension(if cfg!(windows){"exe"}else{"rustite-app"});let s=Command::new("rustc").arg(&app.entry).arg("-O").arg("-o").arg(&out).status().map_err(|e|format!("rustc unavailable: {e}"))?;if !s.success(){return Err("Rust compile failed".into())}(out.to_str().ok_or("invalid output path")?,vec![])},
  "java"=>{let s=Command::new("javac").arg(&app.entry).status().map_err(|e|format!("javac unavailable: {e}"))?;if !s.success(){return Err("Java compile failed".into())}("java",vec!["-cp".into(),app.entry.parent().unwrap_or(Path::new(".")).to_string_lossy().into_owned(),app.entry.file_stem().ok_or("Java file needs class name")?.to_string_lossy().into_owned()])},
  x=>return Err(format!("unsupported language: {x}"))};
 println!("Rustite launching: {}",app.name);
 let status=Command::new(program).args(args).current_dir(app.entry.parent().unwrap_or(Path::new("."))).status().map_err(|e|format!("launch failed: {e}"))?;
 if status.success(){Ok(())}else{Err(format!("app exited with {status}"))}
}
fn main()->ExitCode{match run(){Ok(())=>ExitCode::SUCCESS,Err(e)=>{eprintln!("Rustite: {e}");ExitCode::FAILURE}}}
