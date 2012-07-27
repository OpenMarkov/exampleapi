package org.openmarkov.exampleAPI;

import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

import org.openmarkov.core.inference.InferenceAlgorithm;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.Finding;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.potential.TablePotential;
import org.openmarkov.inference.variableElimination.VariableElimination;
import org.openmarkov.io.probmodel.PGMXReader;
import org.openmarkov.core.exception.InvalidStateException;

/** The repository org.openmarkov.exampleAPI, stored in 
 * https://bitbucket.org/cisiad/org.openmarkov.exampleapi,
 * shows by means of an example how to use OpenMarkov as an API for
 * opening a probabilistic model, introducing evidence and showing the results
 * of inference. In this example the model is a Bayesian network for
 * the differential diagnosis of two diseases, A and B, based on a set
 * of findings, called "two-diseases.pgmx", that was created using 
 * OpenMarkov's GUI. It is stored in this repository at scr/main/resources.
 * It is also available at http://www.cisiad.uned.es/ProbModelXML/examples.
 * 
 * The ultimate goal of this example is to deploy the file exampleAPI.jar
 * on a nexus server using Maven. By executing the jar file, the user can
 * observe the posterior probability of each disease given two different
 * sets of findings.
 * 
 * @author marias 
 * @author fjdiez */
public class ExampleAPI {

	public static void main(String[] args) {
		new ExampleAPI();
	}

	// Constants
	final private String bayesNetworkName = "BN-two-diseases.pgmx";

	// Constructor
	public ExampleAPI() {
		try {
			// Open the file containing the network
			InputStream file = getClass().getClassLoader ().
					getResourceAsStream (bayesNetworkName);

			// Load the Bayesian network
			PGMXReader pgmxReader = new PGMXReader();
			ProbNet probNet = pgmxReader.loadProbNet(file, bayesNetworkName).getProbNet();


			// Create an evidence case
			// (An evidence case is composed of a set of findings)
			EvidenceCase evidence = new EvidenceCase();

			// The first finding we introduce is the presence
			// of the symptom 
			evidence.addFinding(probNet, "Symptom", "present");

			// Create an instance of the inference algorithm
			// In this example, we use the variable elimination algorithm
			InferenceAlgorithm variableElimination = new VariableElimination(probNet);

			// Add the evidence to the algorithm
			// The resolution of the network consists of finding the
			// optimal policies. 
			// In the case of a model that does not contain decision nodes
			// (for example, a Bayesian network), there is no difference between
			// pre-resolution and post-resolution evidence, but if the model
			// contained decision nodes (for example, an influence diagram)
			// evidence introduced before resolving the network is treated 
			// differently from that introduce afterwards.
			variableElimination.setPreResolutionEvidence(evidence);

			// We are interested in the posterior probabilities of the diseases
			Variable disease1 = probNet.getVariable("Disease 1");
			Variable disease2 = probNet.getVariable("Disease 2");
			ArrayList<Variable> variablesOfInterest = new ArrayList<Variable>();
			variablesOfInterest.add(disease1);
			variablesOfInterest.add(disease2);

			// Compute the posterior probabilities
			HashMap<Variable, TablePotential> posteriorProbabilities = 
					variableElimination.getProbsAndUtilities();

			// Print the posterior probabilities on the standard output
			printResults(evidence, variablesOfInterest, posteriorProbabilities);

			// Add a new finding and do inference again
			// (We see that the presence of the sign confirms the presence
			// of Disease 1 with high probability and explains away Disease 2)
			evidence.addFinding(probNet, "Sign", "present");
			posteriorProbabilities = variableElimination.getProbsAndUtilities(variablesOfInterest);
			printResults(evidence, variablesOfInterest, posteriorProbabilities);

		} catch (Exception e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}		
	}

	/** Print the posterior probabilities of the variables of interest on the standard output
	 * @param evidence. <code>EvidenceCase</code> The set of observed findings
	 * @param variablesOfInterest. <code>ArrayList</code> of <code>Variable</code> The variables
	 *  whoseposterior probability we are interested in
	 * @param posteriorProbabilities. <code>HashMap</code>. Each <code>Variable</code> 
	 * is mapped onto a <code>TablePotential</code> containing its posterior probability */
	public void printResults(EvidenceCase evidence, ArrayList<Variable> variablesOfInterest, 
			HashMap<Variable, TablePotential> posteriorProbabilities) {
		System.out.println("Evidence:");
		for (Finding finding : evidence.getFindings()) {
			System.out.print("  " + finding.getVariable() + ": ");
			System.out.println(finding.getState());
		}
		System.out.println("Posterior probabilities: ");
		for (Variable variable : variablesOfInterest) {
			double value;
			TablePotential posteriorProbabilitiesPotential = posteriorProbabilities.get(variable);
			System.out.print("  " + variable + ": ");
			int indexState = -1;
			try {
				indexState = variable.getStateIndex("present");
				value = posteriorProbabilitiesPotential.values[indexState];
				System.out.println(roundedString(value, "0.001"));
			} catch (InvalidStateException e) {
				System.err.println("present state not exists");
				e.printStackTrace();
			}
		}
		System.out.println();
	}


	/** Returns a <code>String</code> of the value rounded to the precision and
	 * with the exact number of decimals; for example, 3.4 with precision 0.001
	 * is "3.400".
	 *
	 * @param valuetwo-diseases.pgmx
	 *            the value to be rounded
	 * @param precisionString
	 *            a <code>String</code>, such as "10", "1", "0.25", or "0.001".
	 * @return rounded value string */

	public static String roundedString(double value, String precisionString) {
		int numDecimals;
		String pointPrecisionString = "";
		int indexE = precisionString.indexOf('E');
		if (indexE != -1) {
			numDecimals = Integer.parseInt(precisionString.substring(indexE +2, indexE +3));

			pointPrecisionString = "0.";
			for (int i=0; i<numDecimals-1; i++) {
				pointPrecisionString += "0";
			}
			pointPrecisionString += "1";

		} else {

			if (precisionString.indexOf(',') == -1 && precisionString.indexOf('.') != -1) {
				precisionString = precisionString.replace('.', ',');
			}
			// place of decimal point in precisionString
			int decimalPoint = precisionString.indexOf(',');
			int one = precisionString.indexOf('1');
			if (decimalPoint != -1 && one != -1) {
				numDecimals = one - decimalPoint ;
			} else {
				numDecimals = -1;
			}
			pointPrecisionString = precisionString.replace(',', '.');
		}
		double precision = Double.valueOf(pointPrecisionString);
		double roundedValue = Math.round(value / precision) * precision;
		// number of decimals in precisionString


		String roundedString = Double.toString(roundedValue);
		if (roundedString.indexOf('.') == -1) {
			roundedString += ",0";
		} else {
			roundedString = roundedString.replace('.', ',');
		}
		// place of decimal point in roundedString

		int roundedStringDecimalPlace = roundedString.indexOf(',');
		int finalLength = roundedStringDecimalPlace + numDecimals + 1;
		if (finalLength <= roundedString.length()) {
			roundedString = roundedString.substring(0, finalLength);
		} else {
			while (finalLength > roundedString.length()) {
				roundedString += "0";
			}
		}
		if (roundedString.indexOf('.') == -1 && roundedString.indexOf(',') != -1) {
			roundedString = roundedString.replace(',', '.');
		}
		return roundedString;
	}

	/**
	 * @param value. <code>double</code>
	 * @param precision. <code>String</code>
	 * @return rounded value with the given precision
	 */
	public static double roundWithPrecision(double value, String precision){

		double valueRounded;
		String rounded;
		//double scale;
		int numDecimals;
		if (precision.equals("0.25") || precision.equals("0.5")) {
			double doublePrecision = Double.valueOf(precision);
			double roundedValue = Math.round(value / doublePrecision) * doublePrecision;
			rounded = Double.toString(roundedValue);
			int precisionStringDecimalPlace = precision.indexOf('.');
			if (precisionStringDecimalPlace != -1) {
				numDecimals = precision.length()
						- precisionStringDecimalPlace - 1;
			} else {
				numDecimals = -1;
			}
		} else {

			int indexE = precision.indexOf('E');
			if (indexE != -1) {
				numDecimals = Integer.parseInt(precision.substring(indexE +2, indexE +3));
			} else {
				int decimalPoint = precision.indexOf('.');
				int one = precision.indexOf('1');
				if (decimalPoint != -1 && one != -1) {
					numDecimals = one - decimalPoint ;
				} else {
					numDecimals = 0;
				}
			}

			String pattern = "#.";
			for (int i = 0; i<numDecimals; i++) {
				pattern += "#";
			}
			DecimalFormat df = new DecimalFormat(pattern);
			rounded = df.format(value);
		}

		int roundedStringDecimalPlace = rounded.indexOf(',');
		if (roundedStringDecimalPlace == -1 && rounded.indexOf('.') == -1) {
			rounded += ",0";
		} else if (rounded.indexOf('.') != -1) {
			rounded = rounded.replace(".", ",");
		}
		roundedStringDecimalPlace = rounded.indexOf(',');
		int finalLength = roundedStringDecimalPlace + numDecimals + 1;
		if (finalLength <= rounded.length()) {
			rounded = rounded.substring(0, finalLength);
		} else {
			while (finalLength > rounded.length()) {
				rounded += "0";
			}
		}
		rounded = rounded.replace(',', '.');
		valueRounded = Double.valueOf(rounded).doubleValue();


		return valueRounded;
	}


}