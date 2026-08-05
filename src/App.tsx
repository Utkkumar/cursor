import { useMemo, useState } from "react";
import {
  Badge,
  CheckIcon,
  FolderIcon,
  PlusIcon,
  priorityTone,
  ProgressBar,
  SearchIcon,
  Sidebar,
  StatCard,
  statusTone,
} from "./components";
import { activities, projects, stats, tasks } from "./data";
import type { Project, Task } from "./types";

type View = "dashboard" | "projects" | "tasks" | "insights";

function Header({ title, subtitle }: { title: string; subtitle: string }) {
  return (
    <header className="flex flex-wrap items-center justify-between gap-4 border-b border-border px-8 py-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">{title}</h1>
        <p className="mt-1 text-sm text-muted">{subtitle}</p>
      </div>
      <div className="flex items-center gap-3">
        <label className="relative">
          <SearchIcon className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted" />
          <input
            type="search"
            placeholder="Search projects or tasks…"
            className="w-64 rounded-xl border border-border bg-panel-hover py-2 pl-10 pr-4 text-sm outline-none transition focus:border-accent focus:ring-2 focus:ring-accent/20"
          />
        </label>
        <button
          type="button"
          className="inline-flex items-center gap-2 rounded-xl bg-accent px-4 py-2 text-sm font-medium text-white transition hover:brightness-110"
        >
          <PlusIcon className="h-4 w-4" />
          New project
        </button>
      </div>
    </header>
  );
}

function ProjectCard({ project }: { project: Project }) {
  return (
    <article className="rounded-2xl border border-border bg-panel p-5 transition hover:border-accent/40 hover:bg-panel-hover">
      <div className="flex items-start justify-between gap-3">
        <div>
          <h3 className="font-medium">{project.name}</h3>
          <p className="mt-1 text-sm text-muted">{project.description}</p>
        </div>
        <Badge tone={statusTone(project.status)}>{project.status}</Badge>
      </div>
      <div className="mt-5">
        <div className="mb-2 flex items-center justify-between text-xs text-muted">
          <span>
            {project.tasksDone}/{project.tasksTotal} tasks
          </span>
          <span>{project.progress}%</span>
        </div>
        <ProgressBar value={project.progress} />
      </div>
      <p className="mt-4 text-xs text-muted">Updated {project.updatedAt}</p>
    </article>
  );
}

function TaskRow({
  task,
  checked,
  onToggle,
}: {
  task: Task;
  checked: boolean;
  onToggle: () => void;
}) {
  const project = projects.find((p) => p.id === task.projectId);

  return (
    <label className="flex cursor-pointer items-center gap-4 rounded-xl border border-border bg-panel px-4 py-3 transition hover:bg-panel-hover">
      <input
        type="checkbox"
        checked={checked}
        onChange={onToggle}
        className="h-4 w-4 rounded border-border accent-accent"
      />
      <div className="flex flex-1 flex-wrap items-center gap-3">
        <span className={checked ? "text-muted line-through" : ""}>{task.title}</span>
        <Badge tone={priorityTone(task.priority)}>{task.priority}</Badge>
        {project && <span className="text-xs text-muted">{project.name}</span>}
      </div>
    </label>
  );
}

function DashboardView() {
  const activeProjects = projects.filter((p) => p.status === "active");

  return (
    <div className="space-y-8 p-8">
      <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Active projects" value={stats.activeProjects} hint="2 shipping this week" />
        <StatCard label="Open tasks" value={stats.openTasks} hint="4 marked high priority" />
        <StatCard label="Completed this week" value={stats.completedThisWeek} hint="+3 vs last week" />
        <StatCard label="Focus hours" value={`${stats.focusHours}h`} hint="On track for daily goal" />
      </section>

      <section>
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-lg font-medium">Active projects</h2>
          <span className="text-sm text-muted">{activeProjects.length} in progress</span>
        </div>
        <div className="grid gap-4 lg:grid-cols-2 xl:grid-cols-3">
          {activeProjects.map((project) => (
            <ProjectCard key={project.id} project={project} />
          ))}
        </div>
      </section>

      <section className="grid gap-6 xl:grid-cols-[1.2fr_0.8fr]">
        <div>
          <h2 className="mb-4 text-lg font-medium">Today&apos;s tasks</h2>
          <div className="space-y-2">
            {tasks.slice(0, 4).map((task) => (
              <div
                key={task.id}
                className="flex items-center gap-3 rounded-xl border border-border bg-panel px-4 py-3"
              >
                <CheckIcon className="h-4 w-4 text-muted" />
                <span className="flex-1 text-sm">{task.title}</span>
                <Badge tone={priorityTone(task.priority)}>{task.priority}</Badge>
              </div>
            ))}
          </div>
        </div>

        <div>
          <h2 className="mb-4 text-lg font-medium">Recent activity</h2>
          <div className="rounded-2xl border border-border bg-panel">
            {activities.map((item, index) => (
              <div
                key={item.id}
                className={`px-4 py-3 ${index !== activities.length - 1 ? "border-b border-border" : ""}`}
              >
                <p className="text-sm">{item.message}</p>
                <p className="mt-1 text-xs text-muted">{item.time}</p>
              </div>
            ))}
          </div>
        </div>
      </section>
    </div>
  );
}

function ProjectsView() {
  return (
    <div className="p-8">
      <div className="mb-6 flex items-center gap-2 text-sm text-muted">
        <FolderIcon className="h-4 w-4" />
        {projects.length} projects total
      </div>
      <div className="grid gap-4 lg:grid-cols-2">
        {projects.map((project) => (
          <ProjectCard key={project.id} project={project} />
        ))}
      </div>
    </div>
  );
}

function TasksView({
  taskState,
  onToggle,
}: {
  taskState: Record<string, boolean>;
  onToggle: (id: string) => void;
}) {
  const openCount = tasks.filter((t) => !taskState[t.id]).length;

  return (
    <div className="p-8">
      <p className="mb-6 text-sm text-muted">
        {openCount} open · {tasks.length - openCount} completed
      </p>
      <div className="mx-auto max-w-3xl space-y-2">
        {tasks.map((task) => (
          <TaskRow
            key={task.id}
            task={task}
            checked={taskState[task.id] ?? task.done}
            onToggle={() => onToggle(task.id)}
          />
        ))}
      </div>
    </div>
  );
}

function InsightsView() {
  const avgProgress = Math.round(
    projects.reduce((sum, p) => sum + p.progress, 0) / projects.length,
  );

  return (
    <div className="space-y-6 p-8">
      <div className="grid gap-4 md:grid-cols-3">
        <StatCard label="Average progress" value={`${avgProgress}%`} hint="Across all projects" />
        <StatCard label="Completion rate" value="62%" hint="Tasks closed on time" />
        <StatCard label="Velocity" value="+18%" hint="Compared to last sprint" />
      </div>

      <div className="rounded-2xl border border-border bg-panel p-6">
        <h2 className="text-lg font-medium">Project health</h2>
        <div className="mt-6 space-y-5">
          {projects.map((project) => (
            <div key={project.id}>
              <div className="mb-2 flex items-center justify-between text-sm">
                <span>{project.name}</span>
                <span className="text-muted">{project.progress}%</span>
              </div>
              <ProgressBar value={project.progress} />
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

const viewMeta: Record<View, { title: string; subtitle: string }> = {
  dashboard: {
    title: "Dashboard",
    subtitle: "Overview of your projects, tasks, and recent activity.",
  },
  projects: {
    title: "Projects",
    subtitle: "Track progress across every initiative in your workspace.",
  },
  tasks: {
    title: "Tasks",
    subtitle: "Manage and prioritize work across all active projects.",
  },
  insights: {
    title: "Insights",
    subtitle: "Progress trends and project health at a glance.",
  },
};

export default function App() {
  const [view, setView] = useState<View>("dashboard");
  const [taskState, setTaskState] = useState<Record<string, boolean>>(() =>
    Object.fromEntries(tasks.map((t) => [t.id, t.done])),
  );

  const content = useMemo(() => {
    switch (view) {
      case "projects":
        return <ProjectsView />;
      case "tasks":
        return (
          <TasksView
            taskState={taskState}
            onToggle={(id) => setTaskState((prev) => ({ ...prev, [id]: !prev[id] }))}
          />
        );
      case "insights":
        return <InsightsView />;
      default:
        return <DashboardView />;
    }
  }, [view, taskState]);

  const meta = viewMeta[view];

  return (
    <div className="flex min-h-screen bg-surface">
      <Sidebar active={view} onNavigate={(id) => setView(id as View)} />
      <main className="flex min-w-0 flex-1 flex-col">
        <Header title={meta.title} subtitle={meta.subtitle} />
        {content}
      </main>
    </div>
  );
}
