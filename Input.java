package Project_1;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Input {

	Print p = new Print();
	Scanner input = new Scanner(System.in);

	public int getChoice(String[] options, String toAsk) {
		int choice = -1;

		while (true) {
			for (int i = 0; i < options.length; i++)
				p.printOption((i + 1) + ". " + options[i]);

			p.printQuestion(toAsk);
			try {
				choice = input.nextInt();
				input.nextLine();
				break;
			} catch (InputMismatchException e) {
				p.printErr("Enter a Numeric Value");
				input.nextLine();
			}
		}
		return choice;
	}

	public String getString(String toAsk) {
		p.printQuestion(toAsk + ": ");
		return input.nextLine();
	}

	public int getInt(String toAsk) {
		int givenNum;

		while (true) {
			p.printQuestion(toAsk + ": ");
			try {
				givenNum = input.nextInt();
				input.nextLine();
				return givenNum;
			} catch (InputMismatchException e) {
				p.printErr("Enter a Numeric Value");
				input.nextLine();
			}
		}
	}

	public double getDouble(String toAsk) {
		double givenNum;

		while (true) {
			p.printQuestion(toAsk + ": ");
			try {
				givenNum = input.nextDouble();
				input.nextLine();
				return givenNum;
			} catch (InputMismatchException e) {
				p.printErr("Enter a numeric value");
				input.nextLine();
			}
		}
	}

}
