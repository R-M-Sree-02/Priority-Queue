package Project_1;

public class Print {

	private String RESET = "\u001B[0m", RED = "\u001B[31m", GREEN = "\u001B[32m", YELLOW = "\u001B[33m",
			BLUE = "\u001B[34m", CYAN = "\u001B[36m", BOLD = "\u001B[1m";

	public void print(String data) {
		System.out.print(data);
	}

	public void println(String data) {
		System.out.println(data);
	}

	public void printErr(String err) {
		System.out.println(RED + err + RESET);
		brLine();
	}

	public void printCor(String data) {
		System.out.println(GREEN + data + RESET);
		brLine();
	}

	public void printOption(String option) {
		System.out.println(CYAN + option+ RESET);
	}

	public void printQuestion(String data) {
		System.out.print(YELLOW + data + RESET);
	}
	
	public void brLine() {
		System.out.println();
	}
}
