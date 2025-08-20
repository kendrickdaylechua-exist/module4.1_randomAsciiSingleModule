package com.exist.app;

import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;
import java.lang.Exception;
import java.util.InputMismatchException;
import java.util.*;

class TableServiceImpl implements TableService{
	private String[] args;
    protected List<List<Element>> tableData = new ArrayList<>();
    protected FileIO fileIO = new FileIO(args);

	public TableServiceImpl(String[] args) {
		this.args = args;
	}

	public void run(String[] args) {
		fileIO = new FileIO(args);
		fileIO.checkArgs();
		tableData = fileIO.getTable();
		printTable();
	}

	public void printTable() {
		String key;
		String value;
		System.out.println("----------");
		for (int i = 0; i < tableData.size(); i++) {
			for (int j = 0; j < tableData.get(i).size(); j++) {
				key = tableData.get(i).get(j).getKey();
				value = tableData.get(i).get(j).getValue();
				System.out.print(key + " , " + value + "   ");
			}
			System.out.println("\n");
		}
	}

	public void search() {
		String searchString = "";
		boolean exists = false;
		String[] searchFound;

		searchString = InputUtil.getStringInput("Search: ");

		for (int r = 0; r < tableData.size(); r++) {
  			for (int col = 0; col < tableData.get(r).size(); col++) {
    			int count = 0;
    			int fromIndex = 0;
		        int keyOccurence = 0;
		        int valueOccurence = 0;
		        boolean keyFound = false;
		        boolean valueFound = false;
		        
		        while ((fromIndex = tableData.get(r).get(col).getKey().indexOf(searchString, fromIndex)) != -1) {
		            keyOccurence++;
		            fromIndex++;
		            keyFound = true;
		        }

		        while ((fromIndex = tableData.get(r).get(col).getValue().indexOf(searchString, fromIndex)) != -1) {
		        	valueOccurence++;
		            fromIndex++;
		            valueFound = true;
		        }

		        if (keyFound && !valueFound) {
		        	System.out.println(keyOccurence + " <" + searchString + "> at key of [" + r + ", "+ col + "]");
		        	exists = true;
		        } else if (valueFound && !keyFound) {
		        	System.out.println(valueOccurence + " <" + searchString + "> at value of [" + r + ", "+ col + "]");
		        	exists = true;
		        } else if (valueFound && keyFound) {
		        	System.out.println(keyOccurence + " <" + searchString + "> at key and " + valueOccurence + " <" + searchString + "> at value of [" + r + ", "+ col + "]");
		        }
  			}
		}
		if (!exists) {
			System.out.println("No result found");
		}
	}

	public void edit() {
		boolean running = true;
		int editRow;
		int editColumn;
		String rowColumnString;
		
		while(running) {
			rowColumnString = InputUtil.getStringInput("Edit [row,column]: ").toLowerCase();
			if (rowColumnString.contains(",") && rowColumnString.charAt(0) == '[' && rowColumnString.charAt(rowColumnString.length() - 1) == ']') {
				try {
					int chopIndex = rowColumnString.indexOf(',');

					String keyString = rowColumnString.substring(1, chopIndex);
					editRow = Integer.parseInt(keyString);

					String colString = rowColumnString.substring(chopIndex+1, rowColumnString.length()-1);
					editColumn = Integer.parseInt(colString);

					if(editRow >= tableData.size() || editColumn >= tableData.get(editRow).size()) {
						throw new IndexOutOfBoundsException("Element does not exists!");
					}
					running = editCheckKeyValue(editRow, editColumn);

				} catch (NumberFormatException e) {
					System.err.println("Invalid input: " + e.getMessage());
					continue;

				} catch (IndexOutOfBoundsException e) {
    				System.err.println("Index Out Of Bounds!");
    				continue;
    			}

			} else {
				System.out.println("Input must be in the format of [row,column]");
			}
		}
		fileIO.writeFile(tableData);
		printTable();	
	}

	public boolean editCheckKeyValue(int editRow, int editColumn) {
		boolean isInvalid = true;
		String editContent;

		while (isInvalid) {
			String option = InputUtil.getStringInput("Key, Value, or Both?: ").toLowerCase();

			switch (option) {
				case "key" -> {
					editContent = InputUtil.getStringInput("Input new value: ");
					tableData.get(editRow).get(editColumn).setKey(editContent);
					isInvalid = false;
				}
				case "value" -> {
					editContent = InputUtil.getStringInput("Input new value: ");
					tableData.get(editRow).get(editColumn).setValue(editContent);
					isInvalid = false;
				}
				case "both" -> {
					editContent = InputUtil.getStringInput("Input new value: ");
					tableData.get(editRow).get(editColumn).setKey(editContent);
					tableData.get(editRow).get(editColumn).setValue(editContent);
					isInvalid = false;
				}
				default -> System.out.println("Invalid Input");
			}
		}
		return false;
	}

	public void addRow() {
		Boolean validInput = false;
		int userInput = 0;

		while(!validInput) {
			try {
				userInput = InputUtil.getIntInput("No. of Cells: ");
				validInput = true;

			} catch (InputMismatchException e) {
				System.err.println("Invalid input: ");

			} catch (Exception e) {
				System.err.println("Something went wrong");
				e.printStackTrace();
			}
		}

		List<Element> innerList = new ArrayList<>();

		for(int i = 0; i < userInput; i++) {
			String keyContent = InputUtil.getStringInput("Input text for key element [" + tableData.size() + "," + i + "]: ");

			String valueContent = InputUtil.getStringInput("Input text for value element [" + tableData.size() + "," + i + "]: ");

			Element element = new Element(keyContent, valueContent);
			innerList.add(element);
		}
		tableData.add(innerList);
		fileIO.writeFile(tableData);
		printTable();
	}

	public void sort() {
		int sortRow = 0;
		boolean valid = false;
		String sortingOption;

		while (!valid) {
			try{
				String userInput = InputUtil.getStringInput("Row to sort: ").toLowerCase().trim().replaceAll("\\s","");
				if (userInput.contains("-")) {
					int chopIndex = userInput.indexOf("-");

					String rowString = userInput.substring(0, chopIndex);
				    sortRow = Integer.parseInt(rowString);

				    sortingOption = userInput.substring(chopIndex+1, userInput.length());
				} else {
					throw new InputMismatchException();
				}

				if (sortRow >= tableData.size()) {
					throw new IndexOutOfBoundsException("Please try again...");
				}

				valid = checkSortingOption(userInput, sortRow, sortingOption);

			} catch (InputMismatchException e) {
				System.err.println("Invalid input: " + e.getMessage());
				System.out.println("Input should be x - <asc,desc>");
				continue;

			} catch (NumberFormatException e) {
				System.err.println(e.getMessage() + "is not a number");
				continue;

			} catch (IndexOutOfBoundsException e) {
				System.err.println("Index Out Of Bounds!");
				continue;

			} catch (Exception e) {
				System.err.println("Something went wrong");
				e.printStackTrace();
				continue;
			}
		}
		fileIO.writeFile(tableData);
		printTable();
	}

	public boolean checkSortingOption(String userInput, int sortRow, String sortingOption) {
		List<Element> sortedRow = tableData.get(sortRow);
		List<String> combinedKeyValueList = new ArrayList<>();
		switch (sortingOption) {
			case "desc" -> {
				// Collections.sort(sortedRow, new Comparator<Element>() {
	   //              @Override
	   //              public int compare(Element e1, Element e2) {
	   //                  String combined1 = e1.getKey() + e1.getValue();
	   //                  String combined2 = e2.getKey() + e2.getValue();
	   //                  return combined2.compareTo(combined1); // descending
	   //              }
	   //          });
	            Collections.sort(sortedRow, (e1, e2) -> {
	            	String combined1 = e1.getKey() + e1.getValue();
                    String combined2 = e2.getKey() + e2.getValue();
                    return combined2.compareTo(combined1); // descending
	            });
				tableData.set(sortRow, sortedRow);
				return true;
			}
			case "asc" -> {
				// Collections.sort(sortedRow, new Comparator<Element>() {
	   //              @Override
	   //              public int compare(Element e1, Element e2) {
	   //                  String combined1 = e1.getKey() + e1.getValue();
	   //                  String combined2 = e2.getKey() + e2.getValue();
	   //                  return combined1.compareTo(combined2); // ascending
	   //              }
	   //          });
	            Collections.sort(sortedRow, (e1, e2) -> {
	            	String combined1 = e1.getKey() + e1.getValue();
                    String combined2 = e2.getKey() + e2.getValue();
                    return combined1.compareTo(combined2); // ascending
	            });

				tableData.set(sortRow, sortedRow);
				return true;
			}
			default -> {
				System.out.println("Invalid Input!");
				return false;
			}
		}
	}

	public void reset() {
		int row = 0;
		int column = 0;
		boolean running = true;
		Random random = new Random();

		tableData.clear();
		
		while (running) {
			String userInput = InputUtil.getStringInput("Input table dimension: ").toLowerCase();
			
			if (userInput.contains("x")) {
				int indexOfx = userInput.indexOf("x");
				try {
					String rowString = userInput.substring(0, indexOfx);
			        row = Integer.parseInt(rowString);

			        String colString = userInput.substring(indexOfx+1, userInput.length());
			        column = Integer.parseInt(colString);
			        running = false;
			    } catch (NumberFormatException e) {
			        System.err.println("Invalid number format: " + e.getMessage());
				}
			} else {
				System.out.println("Input must be in the format of NxN");
			}
		}

		for (int r = 0; r < row; r++) {
			List<Element> innerList = new ArrayList<>();
			for (int col = 0; col < column; col++) {
				String key = "";
				String value = "";
				for (int i = 0; i < 3; i++) {
					char c = (char) random.nextInt(32, 127);
					key += c;
					c = (char) random.nextInt(32, 127);
					value += c;
				}
				Element map = new Element(key, value);
	        	innerList.add(map);
			}
			tableData.add(innerList);
		}

		fileIO.writeFile(tableData);
		printTable();
	}
}