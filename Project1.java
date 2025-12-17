package Project_1;

import java.util.PriorityQueue;

class CPU {
	String projectName;
	double storage, timeTaken;
	int openedAt;
	static int setOpenCount = 1;

	CPU(String name, double storage, double timeTaken) {
		this.projectName = name;
		this.storage = storage;
		this.timeTaken = timeTaken;
		this.openedAt = setOpenCount++;
	}
}

public class Project1 {

	static Input getInp = new Input();
	static Print p = new Print();

	static PriorityQueue<CPU> cpus = new PriorityQueue<>((a, b) -> {
		if (a.storage != b.storage)
			return Double.compare(a.storage, b.storage);
		else if (a.timeTaken != b.timeTaken)
			return Double.compare(a.timeTaken, b.timeTaken);
		else
			return Integer.compare(a.openedAt, b.openedAt);
	});

	public static void main(String[] args) {

		while (true) {
			p.println("\n------------------------ CPU Management ------------------------\n");

			final int choice = getInp.getChoice(
					new String[] { "Add Project", "Remove Project", "View Projects", "Back" }, "Choose an action: ");

			final int AddProject = 1, RemoveProject = 2, ViewProjects = 3, Back = 4;

			switch (choice) {
			case AddProject:
				addProject();
				break;

			case RemoveProject:
				removeProject();
				break;

			case ViewProjects:
				viewProjects();
				break;

			case Back:
				p.println("\n--------------------- Project Finished ---------------------");
				return;

			default:
				p.printErr("Invalid Choice");
			}
		}
	}

	static void addProject() {
		p.println("\n------------------- Add Project -------------------");
		String projectName = getInp.getString("Enter the Project Name");
		double storage = getInp.getDouble("Enter the Storage(GB)"),
				time = getInp.getDouble("Enter the Time Taken(min)");
		cpus.add(new CPU(projectName, storage, time));
		p.println("Project Added Successfully");
	}

	static boolean removeProject() {

		p.println("\n--------------------- Remove Project ---------------------\n");

		int choice = getInp.getChoice(
				new String[] { "Remove by Id", "Remove by Name", "Remove by Time", "Remove by Storage", "Stop" },
				"Choice a Type to Remove: ");

		final int byId = 1, byName = 2, byTime = 3, byStorage = 4, Stop = 5;

		boolean result;

		switch (choice) {
		case byId:
			int idToRemove = getInp.getInt("Enter the Project Name");
			result = cpus.removeIf(a -> a.openedAt == idToRemove);
			break;

		case byName:
			String nameToRemove = getInp.getString("Enter the Project Name");
			result = cpus.removeIf(a -> a.projectName.equals(nameToRemove));
			break;

		case byTime:
			double timeToRemove = getInp.getDouble("Enter the Time Taken of the Project");
			result = cpus.removeIf(a -> a.timeTaken == timeToRemove);
			break;

		case byStorage:
			double storageToRemove = getInp.getDouble("Enter the Storage of the Project");
			result = cpus.removeIf(a -> a.storage == storageToRemove);
			break;

		case Stop:
			p.println("Process Stopped");
			return false;

		default:
			p.printErr("Process Failed");
			return false;
		}

		if (result)
			p.printCor("Project Removed Successfully");
		else
			p.printErr("No Matching Project Found");

		return result;
	}

	static void viewProjects() {

		if (cpus.isEmpty()) {
			p.printErr("No Projects Available");
			return;
		}

		p.println("\n--------------------- Project List ---------------------");

		PriorityQueue<CPU> temp = new PriorityQueue<>(cpus);

		while (!temp.isEmpty()) {
			CPU c = temp.poll();
			p.println("Id: " + c.openedAt + " | Name: " + c.projectName + " | Storage: " + c.storage + " | Time: "
					+ c.timeTaken);
		}
	}
}
