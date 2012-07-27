package org.openmarkov.exampleAPI;

import java.io.File;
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

/** This class contains an example of using OpenMarkov as an API for
 * opening a probabilistic model, introducing evidence and showing the results
 * of inference. More specifically, the model is a Bayesian network for
 * the differential diagnosis of two diseases, A and B, based on a set
 * of findings.
 * 
 * We assume that the network "two-diseases.pgmx" has been created using 
 * OpenMarkov's GUI.
 * 
 * @author marias */
public class ExampleAPI {
	
	public static void main(String[] args) {
		new ExampleAPI();
	}
	
	// Constants
	final private String bayesNetworkName = "two-diseases.pgmx";

	// Constructor
	public ExampleAPI() {
		try {
			// Localize network path
			InputStream file = getClass().getClassLoader ().
					getResourceAsStream (bayesNetworkName);
			
			// Load the Bayesian network
			PGMXReader pgmxReader = new PGMXReader();
			ProbNet probNet = pgmxReader.loadProbNet(file, bayesNetworkName).getProbNet();
			
			// An evidence case is composed of a set of findings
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
			Variable diseaseA = probNet.getVariable("Virus A");
			Variable diseaseB = probNet.getVariable("Virus B");
			ArrayList<Variable> variablesOfInterest = new ArrayList<Variable>();
			variablesOfInterest.add(diseaseA);
			variablesOfInterest.add(diseaseB);
			
			// Compute the posterior probabilities
			HashMap<Variable, TablePotential> posteriorProbabilities = 
					variableElimination.getProbsAndUtilities();
			
			printResults(evidence, variablesOfInterest, posteriorProbabilities);
			
			// Do inference again with more evidence
			evidence.addFinding(probNet, "Virus A", "absent");
			evidence.removeFinding("Symptom");
			
			// Use again the same algorithm but first we should change the pre resolution evidence
			variableElimination.setPreResolutionEvidence(evidence);
			
			// Now we know the value of diseaseA, that is included in the evidence
			variablesOfInterest.remove(diseaseA);
			Variable Symptom = probNet.getVariable("Symptom");
			variablesOfInterest.add(Symptom);
			
			// Invoke the algorithm
			posteriorProbabilities = variableElimination.getProbsAndUtilities(variablesOfInterest);
			
			printResults(evidence, variablesOfInterest, posteriorProbabilities);

		} catch (Exception e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}		
	}
	
	/** @param evidence. <code>EvidenceCase</code>
	 * @param variablesOfInterest. <code>ArrayList</code> of <code>Variable</code>
	 * @param posteriorProbabilities. <code>HashMap</code> of <code>Variable</code> and <code>TablePotential</code> */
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
	
	 /**
     * Returns a <code>String</code> of the value rounded to the precision and
     * with the exact number of decimals; for example, 3.4 with precision 0.001
     * is "3.400".
     *
     * @param value
     *            the value to be rounded
     * @param precisionString
     *            a <code>String</code>, such as "10", "1", "0.25", or "0.001".
     * @return rounded value string
     */
	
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
	 * @author maryebra
	 * 
	 * @param value
	 * @param precision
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
