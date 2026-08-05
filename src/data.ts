import type { Activity, Project, Task } from "./types";

export const projects: Project[] = [
  {
    id: "p1",
    name: "Cursor Workspace",
    description: "Core dashboard and navigation shell for the developer workspace.",
    status: "active",
    progress: 72,
    tasksTotal: 18,
    tasksDone: 13,
    updatedAt: "2 hours ago",
  },
  {
    id: "p2",
    name: "API Integration",
    description: "Connect backend services and wire up authentication flows.",
    status: "active",
    progress: 45,
    tasksTotal: 12,
    tasksDone: 5,
    updatedAt: "Yesterday",
  },
  {
    id: "p3",
    name: "Design System",
    description: "Tokens, components, and accessibility guidelines.",
    status: "paused",
    progress: 30,
    tasksTotal: 9,
    tasksDone: 3,
    updatedAt: "3 days ago",
  },
  {
    id: "p4",
    name: "Launch Checklist",
    description: "Performance, SEO, and deployment readiness.",
    status: "completed",
    progress: 100,
    tasksTotal: 8,
    tasksDone: 8,
    updatedAt: "Last week",
  },
];

export const tasks: Task[] = [
  {
    id: "t1",
    projectId: "p1",
    title: "Polish sidebar navigation",
    done: false,
    priority: "high",
  },
  {
    id: "t2",
    projectId: "p1",
    title: "Add keyboard shortcuts overlay",
    done: false,
    priority: "medium",
  },
  {
    id: "t3",
    projectId: "p1",
    title: "Ship responsive layout",
    done: true,
    priority: "high",
  },
  {
    id: "t4",
    projectId: "p2",
    title: "Define REST endpoints",
    done: false,
    priority: "high",
  },
  {
    id: "t5",
    projectId: "p2",
    title: "Write integration tests",
    done: false,
    priority: "medium",
  },
  {
    id: "t6",
    projectId: "p3",
    title: "Document color tokens",
    done: true,
    priority: "low",
  },
];

export const activities: Activity[] = [
  {
    id: "a1",
    message: "Completed “Ship responsive layout”",
    time: "10 min ago",
  },
  {
    id: "a2",
    message: "Updated API Integration progress to 45%",
    time: "1 hour ago",
  },
  {
    id: "a3",
    message: "Design System marked as paused",
    time: "Yesterday",
  },
  {
    id: "a4",
    message: "Launch Checklist finished — 8/8 tasks done",
    time: "Last week",
  },
];

export const stats = {
  activeProjects: projects.filter((p) => p.status === "active").length,
  openTasks: tasks.filter((t) => !t.done).length,
  completedThisWeek: 14,
  focusHours: 6.5,
};
