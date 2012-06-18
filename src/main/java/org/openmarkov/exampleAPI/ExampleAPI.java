package org.openmarkov.exampleAPI;

import java.util.HashMap;

import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.NetsFactory;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.potential.TablePotential;
import org.openmarkov.inference.variableElimination.VariableElimination;
import org.openmarkov.io.probmodel.PGMXReader;
import org.openmarkov.io.probmodel.PGMXWriter;

/** This class contains minimal examples to use OpenMarkov as a library for:
 * opening probabilistic models, doing inference and showing the results. 
 * 
 * @author marias */
public class ExampleAPI {
	
	public static void main() {
		new ExampleAPI();
	}
	
	// Constants
	final private String bayesNetworkName = "SmallBN-ABC.pgmx";

	// Constructor
	public ExampleAPI() {
		try {
			// Create a Bayesian network
			ProbNet small = NetsFactory.createBayesianNetworkABC();
			
			// Example to write the Bayesian Network
			PGMXWriter.getUniqueInstance().writeProbNet(bayesNetworkName, small);
			
			// Example to load the previously written probNet
			ProbNet probNet = PGMXReader.getUniqueInstance().
					loadProbNet(bayesNetworkName).getProbNet();
			
			// Create an evidence case
			EvidenceCase evidence = new EvidenceCase();
			// As we know that our probNet has a variable with name = A 
			// and it has states: "present" and "absent", we can use this simple method 
			evidence.addFinding(probNet, "A", "present");
			
			// Create object that contains the algorithm variable elimination and initialize it with the probNet
			VariableElimination variableElimination = new VariableElimination(probNet);

			// Add the evidence to the algorithm
			variableElimination.setPostResolutionEvidence(evidence.getFindings());

			// Obtain posterior probabilities
			HashMap<Variable, TablePotential> result = variableElimination.getProbsAndUtilities();
			
			// Print results
			for (Variable variable : result.keySet()) {
				System.out.println(result.get(variable));
			}
		} catch (Exception e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}		
	}
	
	// Methods
}
