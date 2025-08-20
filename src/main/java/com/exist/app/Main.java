package com.exist.app;

public class Main {
	private static TableServiceImpl tableService;

	public static void main(String[] args) {
		tableService = new TableServiceImpl(args);
		tableService.run(args);
		menu();
	}

	private static void menu() {
		boolean running = true;

		while(running) {
			String option = InputUtil.getOptionMenu();
			switch (option) {
				case "search" -> tableService.search();
				case "edit" -> tableService.edit();
				case "add_row" -> tableService.addRow();
				case "sort" -> tableService.sort();
				case "print" -> tableService.printTable();
				case "reset" -> tableService.reset();
				case "x" -> running = false;
				default -> System.out.println("Invalid Input");
			}
		}
		InputUtil.closeScanner();
		System.out.println("Goodbye!");
	}
}