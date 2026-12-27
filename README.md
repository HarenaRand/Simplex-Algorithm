# Simplex Algorithm

A standalone Java implementation of the tableau-based simplex method for linear programming. The project currently serves as an experimental, console-based implementation: it builds a tableau from arrays, performs pivot operations, and prints the intermediate calculations.

## Current capabilities

- Represent a linear objective function and linear constraints using `double` arrays.
- Construct a standard-form tableau with slack variables for `<=` constraints, surplus and artificial variables for `>=` constraints, and artificial variables for `=` constraints.
- Select entering variables using separate maximization and minimization branches.
- Select a leaving row using a positive-ratio calculation, normalize the pivot row, and eliminate the pivot column from the other rows.
- Track basic variables in the last row of the tableau.
- Attempt to remove artificial variable columns after they leave the basis, using separate objective rows for the constant and symbolic `M` terms.
- Stop based on the signs of the objective coefficients or the absence of a positive constraint coefficient in the entering column.
- Print the initial tableau, pivot coordinates, and intermediate tableaux as text.

The maximization/minimization branches and mixed constraint handling are implemented, but they are not comprehensively validated. They should be treated as experimental rather than as a general-purpose solver.

## Requirements

- A Java Development Kit (JDK). Compilation and the bundled example have been checked with JDK 8.
- No external libraries or build tool are required.

## Compile and run

From the project directory:

```sh
javac TestM.java
java TestM
```

Compile the source before running so that execution uses the current implementation rather than a previously compiled `TestM.class`.

## Bundled example

The `main` method currently runs this minimization problem, with decision variables understood to be nonnegative:

```text
Minimize Z = 5*x1 + 6*x2

Subject to:
    -x1 + x2 <= 4
   5*x1 + 3*x2 = 60
            x2 >= 5
    x1, x2 >= 0
```

The final printed tableau for this example corresponds to `x1 = 9`, `x2 = 5`, and an objective value of `75`. With the tableau's sign convention, the objective row's right-hand-side entry is `-75.0`. The program does not print a separate solution summary.

## Define another problem

Edit the arrays and the `maximize` flag in `TestM.main`:

```java
double[] varBasic = { 5, 6 };
double[][] varContraintesGauche = {
    { -1, 1 },
    { 5, 3 },
    { 0, 1 }
};
String[] comparaisons = { "<=", "=", ">=" };
double[] varContraintesDroite = { 4, 60, 5 };
boolean maximize = false;

double[][] tableau = TestM.getFormeStandard(
    varBasic,
    varContraintesGauche,
    varContraintesDroite,
    comparaisons,
    maximize
);
System.out.println(TestM.displayTab(tableau));
TestM.solve(tableau, maximize, comparaisons);
```

`varBasic` contains the objective coefficients. Each row of `varContraintesGauche` contains the coefficients of one constraint; the matching entries in `comparaisons` and `varContraintesDroite` supply its operator and right-hand side. Set `maximize` to `true` for maximization or `false` for minimization.

Use one coefficient per decision variable in every constraint row, and one operator and right-hand-side value per constraint. Inputs are defined in source code; there is no interactive input, file loader, or command-line argument parser.

## Current limitations

- Artificial variable handling needs further review. Initialization assumes that constraints requiring artificial variables occupy the last constraint rows; arbitrary mixed constraint ordering is not reliably supported.
- Constraint operators are compared with Java's `==` rather than `.equals()`. Use the string literals shown above; dynamically constructed strings may be misclassified. Unrecognized operators fall through to the `>=` branch.
- Pivot selection and ratio calculations have edge cases, including zero ratios and division by zero. There is no numerical tolerance for floating-point comparisons, anti-cycling rule, or iteration limit.
- Input dimensions, operator values, and right-hand-side signs are not validated or normalized. Nonnegative decision variables are implicit; free variables and custom bounds are not explicitly supported.
- Stopping does not produce an explicit status distinguishing an optimal solution, an infeasible problem, or an unbounded problem.
- `solve` prints its work and returns `void`; there is no structured solution object or dedicated extraction of variable values and the objective value.
- There is no automated test suite. The bundled example runs successfully, but that does not establish correctness for all linear programs.

## Project files

- `TestM.java`: tableau construction, basis tracking, pivot operations, console formatting, and the example entry point.
- `TestM.class`: a compiled version of the class; it can be regenerated with `javac`.
