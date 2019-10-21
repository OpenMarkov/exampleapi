package org.openmarkov.exampleAPI;

import org.apache.logging.log4j.LogManager;
import org.openmarkov.core.exception.InvalidStateException;
import org.openmarkov.core.io.ProbNetInfo;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.Finding;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Util;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.potential.TablePotential;
import org.openmarkov.inference.variableElimination.*;
import org.openmarkov.inference.variableElimination.tasks.VEEvaluation;
import org.openmarkov.io.probmodel.reader.PGMXReader_0_2;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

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

			/**
			 *  Open a network from a file, path must containt the relative or absolute path to the file.
			 */
			// String networkName = "D:" + File.separator + "org.probmodelxml.networks" + File.separator + "mid" + File.separator + "BN-two-diseases.pgmx" ;
			// InputStream file = new FileInputStream(path + bayesNetworkName);

			/**
			 * Open a file from a resource. In this example, the network is located in the resources folder of the Maven module.
			 */
			String networkName = "BN-two-diseases.pgmx";
			InputStream file = getClass().getClassLoader().getResourceAsStream(networkName);

			// Initialize the parser (0.2)
			PGMXReader_0_2 pgmxReader = new PGMXReader_0_2();
			// Load the network info, stored in the file
			ProbNetInfo probNetInfo = pgmxReader.loadProbNetInfo(networkName, file);

			// Load the network
			ProbNet probNet = probNetInfo.getProbNet();
			// Load the evidence case
			EvidenceCase preResolutionEvidence = probNetInfo.getEvidence().get(0);

			LogManager.getLogger(getClass()).debug("Network opened");


			// Create a new evidence case
			// (An evidence case is composed of a set of findings)
			EvidenceCase evidence = new EvidenceCase();

			// The first finding we introduce is the presence
			// of the symptom
			evidence.addFinding(probNet, "Symptom", "present");

			VEEvaluation veEvaluation = new VEEvaluation(probNet);
			veEvaluation.setPreResolutionEvidence(evidence);

			/**
			 * VEEvaluation allow to compute the global utility, probabiity and the optimal policies
			 */
			veEvaluation.getUtility();
			veEvaluation.getOptimalPolicies();
			veEvaluation.getProbability();

		} catch (Exception e) {
			System.err.println(e.getMessage());
			e.printStackTrace();
		}
	}

}