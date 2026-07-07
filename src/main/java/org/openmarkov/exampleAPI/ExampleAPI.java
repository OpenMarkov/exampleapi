package org.openmarkov.exampleAPI;

import org.apache.logging.log4j.LogManager;
import org.openmarkov.core.io.ProbNetInfo;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.inference.algorithm.variableElimination.tasks.VEEvaluation;
import org.openmarkov.io.probmodel.reader.PGMXReader;

import java.net.URL;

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
 *
 */
public class ExampleAPI {

	public static void main(String[] args) {
		new ExampleAPI();
	}

	// Constructor
	public ExampleAPI() {
		try {
			String networkName = "BN-two-diseases.pgmx";
			URL file = getClass().getClassLoader().getResource(networkName);

			// Initialize the parser (0.2)
			
			PGMXReader pgmxReader = new PGMXReader();
			// Load the network info, stored in the file
			ProbNetInfo probNetInfo = pgmxReader.read(file);

			// Load the network
			ProbNet probNet = probNetInfo.probNet();
			// Load the evidence case
			EvidenceCase preResolutionEvidence = probNetInfo.evidence().get(0);

			LogManager.getLogger(getClass()).debug("Network opened");


			// Create a new evidence case
			// (An evidence case is composed of a set of findings)
			EvidenceCase evidence = new EvidenceCase();

			// The first finding we introduce is the presence
			// of the symptom
			evidence.addFinding(probNet, "Symptom", "present");

			VEEvaluation veEvaluation = new VEEvaluation(probNet);
			veEvaluation.setPreResolutionEvidence(evidence);
			
			veEvaluation.getUtility();
			veEvaluation.getOptimalPolicies();
			veEvaluation.getProbability();
		} catch (Exception e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}
	}

}