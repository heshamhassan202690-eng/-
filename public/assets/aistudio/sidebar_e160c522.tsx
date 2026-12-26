"use client";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { Activity, BookOpen, Brain, CalendarDays, ChartNoAxesCombined, Clock3, Crown, FileQuestion, LayoutDashboard, Settings, ShieldCheck } from "lucide-react";
const links = [
  ["Overview","/",LayoutDashboard],["Question bank","/questions",BookOpen],["Exams & practice","/exams",FileQuestion],
  ["Study planner","/planner",CalendarDays],["Focus timer","/timer",Clock3],["Performance","/analytics",ChartNoAxesCombined],
  ["Flashcards","/flashcards",Brain],["Membership","/membership",Crown]
] as const;
export function Sidebar() {
  const path = usePathname();
  return <aside className="w-[250px] shrink-0 border-r border-line bg-[#0b1321] min-h-screen p-5 hidden lg:flex flex-col">
    <Link href="/" className="flex items-center gap-3 mb-10">
      <div className="w-10 h-10 rounded-xl bg-sky-400/15 border border-sky-300/20 grid place-items-center text-sky-300"><Activity size={22}/></div>
      <div><div className="font-extrabold tracking-[.18em] text-lg">MEDI<span className="text-sky-400">CORE</span></div><div className="text-[10px] muted tracking-[.2em]">LEARN SMARTER</div></div>
    </Link>
    <div className="text-[10px] uppercase tracking-[.2em] muted mb-3">Workspace</div>
    <nav className="space-y-1">{links.map(([label,href,Icon]) => <Link key={href} href={href} className={`flex items-center gap-3 px-3 py-3 rounded-xl text-sm ${path===href ? "bg-sky-400/10 text-sky-300 border border-sky-300/15" : "text-slate-400 hover:text-white hover:bg-white/5"}`}><Icon size={17}/>{label}</Link>)}</nav>
    <div className="mt-auto panel p-4">
      <div className="flex items-center gap-2 text-sky-300 text-xs font-bold"><ShieldCheck size={15}/> YOUR LEARNING SPACE</div>
      <p className="text-xs muted mt-2 leading-5">Build consistency. Track progress. Master every module.</p>
      <Link href="/membership" className="block text-center btn mt-3 text-xs">Explore Premium</Link>
    </div>
  </aside>;
}
