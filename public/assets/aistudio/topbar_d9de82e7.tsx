"use client";
import Link from "next/link";
import { Bell, Search, UserCircle2 } from "lucide-react";
export function Topbar() {
  return <header className="h-[76px] border-b border-line flex items-center justify-between px-5 md:px-8">
    <div><div className="text-xs muted">MEDICAL LEARNING PLATFORM</div><div className="font-semibold">Your workspace</div></div>
    <div className="flex items-center gap-3"><div className="hidden md:flex items-center gap-2 field !w-64 !py-2 text-xs muted"><Search size={15}/> Search topics, questions...</div><button className="btn-secondary !p-2"><Bell size={17}/></button><Link href="/login" className="flex items-center gap-2 text-sm text-slate-300 hover:text-sky-300"><UserCircle2 className="text-sky-300"/><span className="hidden sm:block">Sign in</span></Link></div>
  </header>;
}
