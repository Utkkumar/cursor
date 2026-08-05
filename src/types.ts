export type ProjectStatus = "active" | "paused" | "completed";

export type Project = {
  id: string;
  name: string;
  description: string;
  status: ProjectStatus;
  progress: number;
  tasksTotal: number;
  tasksDone: number;
  updatedAt: string;
};

export type Task = {
  id: string;
  projectId: string;
  title: string;
  done: boolean;
  priority: "low" | "medium" | "high";
};

export type Activity = {
  id: string;
  message: string;
  time: string;
};
