"use client";
import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { createClient } from "@/lib/supabase/client";
import { Activity, ArrowLeft, LockKeyhole, Mail } from "lucide-react";

export default function LoginPage(){
  const [mode,setMode]=useState<"login"|"signup">("login");
  const [email,setEmail]=useState("");
  const [password,setPassword]=useState("");
  const [name,setName]=useState("");
  const [message,setMessage]=useState("");
  const [busy,setBusy]=useState(false);
  const router=useRouter();
  const supabase=createClient();

  async function submit(e:React.FormEvent){
    e.preventDefault();setBusy(true);setMessage("");
    if(mode==="signup"){
      const {error}=await supabase.auth.signUp({email,password,options:{data:{full_name:name},emailRedirectTo:`${location.origin}/` }});
      setMessage(error?error.message:"Account created. Check your email if confirmation is enabled, then sign in.");
    } else {
      const {error}=await supabase.auth.signInWithPassword({email,password});
      if(error)setMessage(error.message);else router.push("/");
    }
    setBusy(false);
  }
  return <main className="min-h-screen grid lg:grid-cols-2">
    <section className="hidden lg:flex flex-col justify-between p-12 bg-[radial-gradient(ellipse_at_top_left,_#123451,_#0b1321_55%,_#080d18)]">
      <Link href="/" className="flex items-center gap-3"><div className="w-11 h-11 rounded-xl bg-sky-400/15 grid place-items-center text-sky-300"><Activity/></div><span className="font-extrabold tracking-[.18em] text-xl">MEDI<span className="text-sky-400">CORE</span></span></Link>
      <div><div className="text-sky-300 text-xs tracking-[.25em] mb-4">SMART MEDICAL LEARNING</div><h1 className="text-5xl font-extrabold leading-tight max-w-xl">Learn with purpose.<br/><span className="gradient-text">Progress with evidence.</span></h1><p className="muted mt-5 max-w-md leading-7">One workspace for your question bank, exams, focus sessions and learning analytics.</p></div>
      <div className="text-xs muted">MEDICORE · YOUR LEARNING SPACE</div>
    </section>
    <section className="flex items-center justify-center p-6">
      <div className="w-full max-w-md">
        <Link href="/" className="inline-flex items-center gap-2 muted text-sm mb-10"><ArrowLeft size={15}/> Back to home</Link>
        <div className="lg:hidden flex items-center gap-3 mb-8"><Activity className="text-sky-300"/><b className="tracking-widest">MEDICORE</b></div>
        <div className="text-xs tracking-widest text-sky-300">WELCOME TO MEDICORE</div>
        <h2 className="text-3xl font-bold mt-2">{mode==="login"?"Sign in":"Create your account"}</h2>
        <p className="muted text-sm mt-2">{mode==="login"?"Continue your learning journey.":"Start organizing your medical learning."}</p>
        <form onSubmit={submit} className="space-y-4 mt-8">
          {mode==="signup"&&<input className="field" placeholder="Full name" value={name} onChange={e=>setName(e.target.value)} required/>}
          <label className="block"><span className="text-xs muted">Email address</span><div className="relative mt-2"><Mail className="absolute left-3 top-3 text-slate-500" size={17}/><input className="field pl-10" type="email" value={email} onChange={e=>setEmail(e.target.value)} required/></div></label>
          <label className="block"><span className="text-xs muted">Password</span><div className="relative mt-2"><LockKeyhole className="absolute left-3 top-3 text-slate-500" size={17}/><input className="field pl-10" type="password" minLength={8} value={password} onChange={e=>setPassword(e.target.value)} required/></div></label>
          <button disabled={busy} className="btn w-full disabled:opacity-50">{busy?"Please wait...":mode==="login"?"Sign in":"Create account"}</button>
        </form>
        {message&&<p className="panel p-3 text-sm text-sky-200 mt-4">{message}</p>}
        <p className="text-sm muted mt-6 text-center">{mode==="login"?"New to MEDICORE?":"Already have an account?"} <button className="text-sky-300 font-semibold" onClick={()=>{setMode(mode==="login"?"signup":"login");setMessage("")}}>{mode==="login"?"Create account":"Sign in"}</button></p>
        <p className="text-[11px] muted mt-8 leading-5">By continuing, you agree to use the platform responsibly and comply with its terms and privacy policy.</p>
      </div>
    </section>
  </main>;
}
