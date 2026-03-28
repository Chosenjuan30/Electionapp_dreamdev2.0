package dreamdev.moniepoint;

import dreamdev.moniepoint.controllers.AdminController;
import dreamdev.moniepoint.controllers.ElectionController;
import dreamdev.moniepoint.controllers.VoterController;
import dreamdev.moniepoint.data.models.Admin;
import dreamdev.moniepoint.data.models.Candidate;
import dreamdev.moniepoint.data.models.ElectionStatus;
import dreamdev.moniepoint.data.repositories.*;
import dreamdev.moniepoint.dtos.requests.*;
import dreamdev.moniepoint.dtos.responses.*;
import dreamdev.moniepoint.exceptions.ElectionAppException;
import dreamdev.moniepoint.services.*;
import dreamdev.moniepoint.utils.IdGenerator;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.Scanner;

/**
 * Application entry point for the Dreamdev Moniepoint Election System.
 *
 * <p>Bootstraps all dependencies manually (no DI framework), then drives
 * a menu-driven console interface. The architecture is:
 * <pre>
 *   Main (UI)  →  Controllers  →  Services  →  Repositories  →  Models
 * </pre>
 * </p>
 */
public class Main {

    // ──────────────────────── Shared Scanner ─────────────────────────
    private static final Scanner scanner = new Scanner(System.in);

    // ──────────────────────── Controllers ────────────────────────────
    private static VoterController voterController;
    private static ElectionController electionController;
    private static AdminController adminController;

    // ──────────────────────── Session State ──────────────────────────
    private static String loggedInVoterId = null;
    private static String loggedInVoterName = null;
    private static boolean adminLoggedIn = false;

    // ─────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        bootstrapApplication();
        printWelcomeBanner();
        runMainMenu();
    }

    // ═══════════════════════ Bootstrap ═══════════════════════════════

    /**
     * Manually wires all repositories, services, and controllers.
     * Also bootstraps the default admin account.
     */
    private static void bootstrapApplication() {
        // Repositories
        VoterRepository voterRepository = new VoterRepositoryImpl();
        ElectionRepository electionRepository = new ElectionRepositoryImpl();
        VoteRepository voteRepository = new VoteRepositoryImpl();

        // Bootstrap admin account — credentials: admin / admin123
        Admin admin = Admin.builder()
                .id(IdGenerator.generateId())
                .username("admin")
                .password(BCrypt.hashpw("admin123", BCrypt.gensalt()))
                .build();

        // Services
        VoterService voterService = new VoterServiceImpl(voterRepository);
        ElectionService electionService = new ElectionServiceImpl(electionRepository, voterRepository, voteRepository);
        AdminService adminService = new AdminServiceImpl(admin);

        // Controllers
        voterController = new VoterController(voterService);
        electionController = new ElectionController(electionService);
        adminController = new AdminController(adminService);
    }

    // ═══════════════════════ Main Menu ═══════════════════════════════

    private static void runMainMenu() {
        while (true) {
            printLine();
            System.out.println("  MAIN MENU");
            printLine();
            System.out.println("  [1] Register as a Voter");
            System.out.println("  [2] Voter Login");
            System.out.println("  [3] Admin Login");
            System.out.println("  [4] View All Elections");
            System.out.println("  [0] Exit");
            printLine();
            System.out.print("  Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleVoterRegistration();
                case "2" -> handleVoterLogin();
                case "3" -> handleAdminLogin();
                case "4" -> handleViewAllElections();
                case "0" -> {
                    printSuccess("Thank you for using Dreamdev Election System. Goodbye!");
                    System.exit(0);
                }
                default -> printError("Invalid option. Please choose a number from the menu.");
            }
        }
    }

    // ═══════════════════════ Voter Registration ═══════════════════════

    private static void handleVoterRegistration() {
        printHeader("VOTER REGISTRATION");

        String firstName = prompt("First Name");
        String lastName = prompt("Last Name");
        String email = prompt("Email Address");
        String password = prompt("Password (min 6 characters)");
        String confirmPassword = prompt("Confirm Password");

        VoterRegistrationRequest request = VoterRegistrationRequest.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(password)
                .confirmPassword(confirmPassword)
                .build();

        try {
            ApiResponse<VoterRegistrationResponse> response = voterController.registerVoter(request);
            VoterRegistrationResponse data = response.getData();
            printSuccess(response.getMessage());
            System.out.println("  Voter ID   : " + data.getVoterId());
            System.out.println("  Full Name  : " + data.getFullName());
            System.out.println("  Email      : " + data.getEmail());
            System.out.println("  Registered : " + data.getRegisteredAt());
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    // ═══════════════════════ Voter Login ══════════════════════════════

    private static void handleVoterLogin() {
        printHeader("VOTER LOGIN");

        String email = prompt("Email Address");
        String password = prompt("Password");

        LoginRequest request = LoginRequest.builder()
                .identifier(email)
                .password(password)
                .build();

        try {
            ApiResponse<LoginResponse> response = voterController.loginVoter(request);
            LoginResponse data = response.getData();
            loggedInVoterId = data.getUserId();
            loggedInVoterName = data.getFullName();
            printSuccess(response.getMessage());
            runVoterMenu();
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    // ═══════════════════════ Voter Menu ═══════════════════════════════

    private static void runVoterMenu() {
        while (true) {
            printLine();
            System.out.println("  VOTER MENU  —  Logged in as: " + loggedInVoterName);
            printLine();
            System.out.println("  [1] View All Elections");
            System.out.println("  [2] Cast My Vote");
            System.out.println("  [3] View Election Results");
            System.out.println("  [0] Logout");
            printLine();
            System.out.print("  Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleViewAllElections();
                case "2" -> handleCastVote();
                case "3" -> handleViewResults();
                case "0" -> {
                    loggedInVoterId = null;
                    loggedInVoterName = null;
                    printSuccess("You have been logged out. Goodbye!");
                    return;
                }
                default -> printError("Invalid option. Please choose a number from the menu.");
            }
        }
    }

    // ═══════════════════════ Cast Vote ════════════════════════════════

    private static void handleCastVote() {
        printHeader("CAST YOUR VOTE");

        ApiResponse<List<ElectionResponse>> allElections = electionController.getAllElections();
        List<ElectionResponse> openElections = allElections.getData()
                .stream()
                .filter(e -> e.getStatus() == ElectionStatus.ONGOING)
                .toList();

        if (openElections.isEmpty()) {
            printError("There are no open elections at this time.");
            return;
        }

        System.out.println("\n  Open Elections:");
        for (int i = 0; i < openElections.size(); i++) {
            ElectionResponse e = openElections.get(i);
            System.out.printf("  [%d] %s — %s%n", i + 1, e.getTitle(), e.getDescription());
        }

        int electionChoice = promptInt("Select election number", 1, openElections.size());
        ElectionResponse selectedElection = openElections.get(electionChoice - 1);

        System.out.println("\n  Candidates in '" + selectedElection.getTitle() + "':");
        List<Candidate> candidates = selectedElection.getCandidates();
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            System.out.printf("  [%d] %s — %s (%s)%n", i + 1, c.getFullName(), c.getPosition(), c.getParty());
            System.out.println("      Manifesto: " + c.getManifesto());
        }

        int candidateChoice = promptInt("Select candidate number", 1, candidates.size());
        Candidate selectedCandidate = candidates.get(candidateChoice - 1);

        System.out.println("\n  You are about to vote for: " + selectedCandidate.getFullName());
        String confirm = prompt("Confirm vote? (yes/no)");

        if (!confirm.equalsIgnoreCase("yes")) {
            printError("Vote cancelled.");
            return;
        }

        VoteRequest request = VoteRequest.builder()
                .voterId(loggedInVoterId)
                .candidateId(selectedCandidate.getId())
                .electionId(selectedElection.getElectionId())
                .build();

        try {
            ApiResponse<VoteResponse> response = electionController.castVote(request);
            VoteResponse data = response.getData();
            printSuccess(response.getMessage());
            System.out.println("  Vote ID       : " + data.getVoteId());
            System.out.println("  Candidate     : " + data.getCandidateName());
            System.out.println("  Election      : " + data.getElectionTitle());
            System.out.println("  Timestamp     : " + data.getVotedAt());
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    // ═══════════════════════ View Results ═════════════════════════════

    private static void handleViewResults() {
        printHeader("ELECTION RESULTS");

        ApiResponse<List<ElectionResponse>> allElections = electionController.getAllElections();
        List<ElectionResponse> eligibleElections = allElections.getData()
                .stream()
                .filter(e -> e.getStatus() != ElectionStatus.PENDING)
                .toList();

        if (eligibleElections.isEmpty()) {
            printError("No results available yet. Elections may still be pending.");
            return;
        }

        System.out.println("\n  Elections with Results:");
        for (int i = 0; i < eligibleElections.size(); i++) {
            ElectionResponse e = eligibleElections.get(i);
            System.out.printf("  [%d] %s [%s]%n", i + 1, e.getTitle(), e.getStatus());
        }

        int choice = promptInt("Select election number", 1, eligibleElections.size());
        String electionId = eligibleElections.get(choice - 1).getElectionId();

        try {
            ApiResponse<ResultResponse> response = electionController.getElectionResults(electionId);
            ResultResponse results = response.getData();
            printSuccess(response.getMessage());
            printResults(results);
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    private static void printResults(ResultResponse results) {
        System.out.println("\n  ┌─────────────────────────────────────────────────────┐");
        System.out.printf("  │  Election : %-39s│%n", results.getElectionTitle());
        System.out.printf("  │  Winner   : %-39s│%n", results.getWinner());
        System.out.printf("  │  Total Votes: %-37d│%n", results.getTotalVotes());
        System.out.println("  ├─────────────┬──────────────────────┬──────┬──────────┤");
        System.out.println("  │ Rank        │ Candidate            │Votes │    %     │");
        System.out.println("  ├─────────────┼──────────────────────┼──────┼──────────┤");

        List<ResultResponse.CandidateResult> candidateResults = results.getResults();
        for (int i = 0; i < candidateResults.size(); i++) {
            ResultResponse.CandidateResult r = candidateResults.get(i);
            System.out.printf("  │ #%-10d│ %-20s │ %-4d │ %7.2f%% │%n",
                    i + 1, r.getCandidateName(), r.getVoteCount(), r.getPercentage());
        }
        System.out.println("  └─────────────┴──────────────────────┴──────┴──────────┘");
    }

    // ═══════════════════════ Admin Login ══════════════════════════════

    private static void handleAdminLogin() {
        printHeader("ADMIN LOGIN");
        System.out.println("  Default credentials → username: admin | password: admin123");
        printLine();

        String username = prompt("Username");
        String password = prompt("Password");

        LoginRequest request = LoginRequest.builder()
                .identifier(username)
                .password(password)
                .build();

        try {
            ApiResponse<LoginResponse> response = adminController.loginAdmin(request);
            adminLoggedIn = true;
            printSuccess(response.getMessage());
            runAdminMenu();
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    // ═══════════════════════ Admin Menu ═══════════════════════════════

    private static void runAdminMenu() {
        while (true) {
            printLine();
            System.out.println("  ADMIN MENU  —  Administrator");
            printLine();
            System.out.println("  [1] Create Election");
            System.out.println("  [2] Add Candidate to Election");
            System.out.println("  [3] Open Election (Start Voting)");
            System.out.println("  [4] Close Election (End Voting)");
            System.out.println("  [5] View All Elections");
            System.out.println("  [6] View Election Results");
            System.out.println("  [7] View All Registered Voters");
            System.out.println("  [0] Logout");
            printLine();
            System.out.print("  Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleCreateElection();
                case "2" -> handleAddCandidate();
                case "3" -> handleOpenElection();
                case "4" -> handleCloseElection();
                case "5" -> handleViewAllElections();
                case "6" -> handleViewResults();
                case "7" -> handleViewAllVoters();
                case "0" -> {
                    adminLoggedIn = false;
                    printSuccess("Admin logged out successfully.");
                    return;
                }
                default -> printError("Invalid option. Please choose a number from the menu.");
            }
        }
    }

    // ═══════════════════════ Admin Operations ═════════════════════════

    private static void handleCreateElection() {
        printHeader("CREATE ELECTION");

        String title = prompt("Election Title");
        String description = prompt("Election Description");

        CreateElectionRequest request = CreateElectionRequest.builder()
                .title(title)
                .description(description)
                .build();

        try {
            ApiResponse<ElectionResponse> response = electionController.createElection(request);
            ElectionResponse data = response.getData();
            printSuccess(response.getMessage());
            System.out.println("  Election ID : " + data.getElectionId());
            System.out.println("  Title       : " + data.getTitle());
            System.out.println("  Status      : " + data.getStatus());
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    private static void handleAddCandidate() {
        printHeader("ADD CANDIDATE");

        ApiResponse<List<ElectionResponse>> allElections = electionController.getAllElections();
        List<ElectionResponse> editableElections = allElections.getData()
                .stream()
                .filter(e -> e.getStatus() != ElectionStatus.CLOSED)
                .toList();

        if (editableElections.isEmpty()) {
            printError("No elections available to add candidates to.");
            return;
        }

        System.out.println("\n  Available Elections:");
        for (int i = 0; i < editableElections.size(); i++) {
            ElectionResponse e = editableElections.get(i);
            System.out.printf("  [%d] %s [%s]%n", i + 1, e.getTitle(), e.getStatus());
        }

        int electionChoice = promptInt("Select election number", 1, editableElections.size());
        String electionId = editableElections.get(electionChoice - 1).getElectionId();

        String firstName = prompt("Candidate First Name");
        String lastName = prompt("Candidate Last Name");
        String party = prompt("Party / Affiliation");
        String position = prompt("Position Contesting For");
        String manifesto = prompt("Manifesto (brief summary)");

        AddCandidateRequest request = AddCandidateRequest.builder()
                .electionId(electionId)
                .firstName(firstName)
                .lastName(lastName)
                .party(party)
                .position(position)
                .manifesto(manifesto)
                .build();

        try {
            ApiResponse<ElectionResponse> response = electionController.addCandidate(request);
            printSuccess(response.getMessage());
            System.out.println("  Candidates now in this election: " +
                    response.getData().getCandidates().size());
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    private static void handleOpenElection() {
        printHeader("OPEN ELECTION");
        String electionId = selectElectionByStatus(ElectionStatus.PENDING, "pending");
        if (electionId == null) return;

        try {
            ApiResponse<ElectionResponse> response = electionController.openElection(electionId);
            printSuccess(response.getMessage());
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    private static void handleCloseElection() {
        printHeader("CLOSE ELECTION");
        String electionId = selectElectionByStatus(ElectionStatus.ONGOING, "ongoing");
        if (electionId == null) return;

        try {
            ApiResponse<ElectionResponse> response = electionController.closeElection(electionId);
            printSuccess(response.getMessage());
        } catch (ElectionAppException e) {
            printError(e.getMessage());
        }
    }

    private static void handleViewAllVoters() {
        printHeader("ALL REGISTERED VOTERS");

        ApiResponse<List<VoterRegistrationResponse>> response = voterController.getAllVoters();
        List<VoterRegistrationResponse> voters = response.getData();

        if (voters.isEmpty()) {
            printError("No voters have registered yet.");
            return;
        }

        System.out.printf("%n  %-5s %-25s %-30s %-20s%n", "#", "Full Name", "Email", "Registered At");
        printLine();
        for (int i = 0; i < voters.size(); i++) {
            VoterRegistrationResponse v = voters.get(i);
            System.out.printf("  %-5d %-25s %-30s %-20s%n",
                    i + 1, v.getFullName(), v.getEmail(),
                    v.getRegisteredAt().toLocalDate());
        }
        System.out.println("\n  Total: " + voters.size() + " voter(s).");
    }

    private static void handleViewAllElections() {
        printHeader("ALL ELECTIONS");

        ApiResponse<List<ElectionResponse>> response = electionController.getAllElections();
        List<ElectionResponse> elections = response.getData();

        if (elections.isEmpty()) {
            printError("No elections found.");
            return;
        }

        for (ElectionResponse e : elections) {
            System.out.println("\n  ─── " + e.getTitle() + " ───");
            System.out.println("  ID          : " + e.getElectionId());
            System.out.println("  Description : " + e.getDescription());
            System.out.println("  Status      : " + e.getStatus());
            System.out.println("  Candidates  : " + e.getCandidates().size());
            System.out.println("  Total Votes : " + e.getTotalVotes());

            if (!e.getCandidates().isEmpty()) {
                System.out.println("  Candidate List:");
                for (Candidate c : e.getCandidates()) {
                    System.out.printf("    • %s — %s (%s)%n",
                            c.getFullName(), c.getPosition(), c.getParty());
                }
            }
        }
    }

    // ═══════════════════════ Utility Helpers ══════════════════════════

    /**
     * Displays elections filtered by status and returns the selected election ID.
     * Returns null if no matching elections exist.
     */
    private static String selectElectionByStatus(ElectionStatus status, String label) {
        ApiResponse<List<ElectionResponse>> allElections = electionController.getAllElections();
        List<ElectionResponse> filtered = allElections.getData()
                .stream()
                .filter(e -> e.getStatus() == status)
                .toList();

        if (filtered.isEmpty()) {
            printError("No " + label + " elections found.");
            return null;
        }

        System.out.println("\n  " + label.toUpperCase() + " Elections:");
        for (int i = 0; i < filtered.size(); i++) {
            System.out.printf("  [%d] %s%n", i + 1, filtered.get(i).getTitle());
        }

        int choice = promptInt("Select election number", 1, filtered.size());
        return filtered.get(choice - 1).getElectionId();
    }

    /** Prompts the user for a text input and returns the trimmed result. */
    private static String prompt(String label) {
        System.out.print("  " + label + ": ");
        return scanner.nextLine().trim();
    }

    /**
     * Prompts the user for an integer within a valid range.
     * Re-prompts until a valid value is provided.
     */
    private static int promptInt(String label, int min, int max) {
        while (true) {
            System.out.print("  " + label + " (" + min + "-" + max + "): ");
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
                printError("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                printError("Invalid input. Please enter a number.");
            }
        }
    }

    private static void printWelcomeBanner() {
        System.out.println();
        System.out.println("  ╔════════════════════════════════════════════════════════╗");
        System.out.println("  ║     DREAMDEV MONIEPOINT ELECTION SYSTEM  v1.0          ║");
        System.out.println("  ║     Transparent · Secure · Fair                        ║");
        System.out.println("  ╚════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void printHeader(String title) {
        System.out.println();
        printLine();
        System.out.println("  " + title);
        printLine();
    }

    private static void printLine() {
        System.out.println("  ────────────────────────────────────────────────────────");
    }

    private static void printSuccess(String message) {
        System.out.println("\n  ✔  " + message);
    }

    private static void printError(String message) {
        System.out.println("\n  ✘  ERROR: " + message);
    }
}
