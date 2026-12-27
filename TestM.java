public class TestM {

    // Find the maximum value and its index in a one-dimensional array. 
    public static int getIndiceMax(double[] tab) {
        int indice = 0;
        double max = tab[0];

        for(int i = 1; i<tab.length-1; i++) {
            if(max < tab[i]) {
                max = tab[i];
                indice = i;
            }
        }

        return indice;
    }

    // Find the minimum nonzero value and its index in a one-dimensional array. 
    public static int getIndiceMin(double[] tab) {
        int indice = getIndiceMax(tab);        
        double min = tab[indice];

        for(int i = 0; i<tab.length-1; i++) {
            if(min > tab[i] && tab[i]!=0) {
                min = tab[i];
                indice = i;
            }
        }
        return indice;
    }

    // Find the longest string representation of a number in a 
    // two-dimensional array.
    public static int getStringMax(double[][] tab) {
        int longueur = 0;
        String temp = ""; 

        for(int i = 0; i<tab.length; i++) {
            for(int j = 0; j<tab[i].length; j++) {
                int tempL = String.valueOf(tab[i][j]).toCharArray().length;
                longueur = tempL>longueur ? tempL : longueur;
            }
        }        

        return longueur;
    }

    // Revision complete.
    // Stopping condition: the objective row contains only nonpositive values
    // for maximization, or nonnegative values for minimization.
    public static boolean arret(double[][] tab, boolean maximize) {
        int compte = 0;
        
        if(maximize == true) {
            for(int i = 0; i<tab[tab.length-1].length-1; i++) {
                if( tab[tab.length-2][i] > 0 )
                    return false;
            
            }
        } else {
            for(int i = 0; i<tab[tab.length-1].length-1; i++) {
                if( tab[tab.length-2][i] < 0 )                    
                    return false;                
                    
            }
        }
        //System.out.println(compte);
        //System.out.println(tab[tab.length-1].length);

        return true;
    }

    // Revision complete.
    // Stopping condition: the entering column
    // contains only nonpositive constraint coefficients.
    // ------------Needs review------------------
    // Identify the pivot column (its index is required). (Done)
    // Check whether it contains only nonpositive values. (Done)
    public static boolean arret2(double[][] tab,int indice) {
        int compte = 0;

        for(int i = 0; i<tab.length-2; i++) {
            if(tab[i][indice] > 0)
                return false;                                        
        }
        
        return true;
    }

    // Revision complete.
    // Find the row with the smallest positive ratio of the last-column value 
    // to the corresponding value in the specified column.
    public static int getMinLine(int indice, double[][] tab) {
        double min = tab[0][tab[0].length-1]/tab[0][indice];
        int indiceMin = 0;

        for(int i = 0; i<tab.length-1; i++) {
            if((tab[i][tab[i].length-1]/tab[i][indice]) > 0) {
                min = (tab[i][tab[i].length-1]/tab[i][indice]);
                indiceMin = i;
                break;
            }
        } 

        for(int i = 1; i<tab.length-1; i++) {
            double temp = (tab[i][tab[i].length-1]/tab[i][indice]) > 0 ? tab[i][tab[i].length-1]/tab[i][indice] : min ;
            if(temp < min) {
                min = temp;
                indiceMin = i;
            }
        }

        return indiceMin;
    }

    // Count slack/surplus variables and artificial variables.
    public static int[] getNbrEetA(String[] comp) {
        int[] nbrEetA = new int[2];
        for(int i = 0; i<comp.length; i++) {
            if(comp[i] == "<=")
                nbrEetA[0]++;
            else if(comp[i] == "=")
                nbrEetA[1]++;
            else {
                nbrEetA[0]++;
                nbrEetA[1]++;
            }
        }
        return nbrEetA;   
    }

    // Build the slack/surplus and artificial variable columns. 
    // Return a two-dimensional array of their standard-form coefficients.
    public static double[][] getStandardEetA(String[] comp) {
        int[] nbrEetA = getNbrEetA(comp);
        double[][] table = new double[comp.length][nbrEetA[0]+nbrEetA[1]];
        int indiceEcart = 0;
        int indiceArtif = 0;
        for(int i = 0; i<comp.length; i++) {
            if(comp[i] == "<=") {
                table[i][indiceEcart] = 1;
                indiceEcart++;
            }
            else if(comp[i] == "=") {
                table[i][nbrEetA[0]+indiceArtif] = 1;
                indiceArtif++;
            }
            else {
                table[i][indiceEcart] = -1;
                table[i][nbrEetA[0]+indiceArtif] = 1;
                indiceArtif++;
                indiceEcart++;
            }
        }

        return table;
    }

    // Construct the initial basis.
    // Store the one-based constraint row index for each basic variable;
    // store 0 for nonbasic variables.
    public static double[] constructBase(int[] nbrEetA, double[][] EtA, int varHorsBase) {
        double[] tab = new double[nbrEetA[0] + nbrEetA[1] + varHorsBase + 1];
        boolean exist = false;
        int compteur = 1;
        
        for(int i = 0; i<EtA.length; i++, exist = false, compteur++) {
            for(int j = nbrEetA[0]; j < EtA[i].length; j++) {
                if(EtA[i][j] == 1) {
                    tab[varHorsBase + j] = compteur;
                    exist = true;
                    break;
                }
            }
            if(exist == false) {
                tab[varHorsBase + compteur - 1] = compteur;
            }                
        }        

        return tab;
    }

    // Update the basis when variables enter and leave.
    public static void modifierBase(double[] base,int entree, int sortie) {

        for(int i = 0; i < base.length; i++) {
            if(base[i] == (sortie+1)){
                base[entree] = base[i];
                base[i] = 0;
            }

        }
             
    }

    // Remove artificial variable columns once they have left the basis.
    public static double[][] endArtificiel(double[][] tab, int[] nbrEetA) {
        int indice = tab[0].length - nbrEetA[1] - 1;
        
        for(int i = indice; i<tab[0].length; i++) {
            if(tab[tab.length-1][i] != 0)
                return null;
        }

        double[][] copy = new double[tab.length][tab[0].length];
        
        for(int i = 0; i<copy.length ; i++) {
            for(int j = 0; j<copy[i].length; j++)
                copy[i][j] = tab[i][j];
        }

        double[] tempo = copy[tab.length-2];
        copy[copy.length-2] = copy[copy.length-3];
        copy[copy.length-3] = tempo;

        for(int i = 0; i<tab[0].length; i++) 
            copy[tab.length-3][i] *= 0;
                
        System.out.println("On sort");        
        System.out.println(displayTab(copy));

        double[][] temp = new double[tab.length][tab[0].length - nbrEetA[1]];
        int indice2 = 0;
        for(int h = 0; h<temp.length; h++) {
            for(int i = 0; i<temp[0].length; i++) {
                temp[h][i] = i != temp[0].length-1 ? copy[h][i] : copy[h][tab[0].length-1];
            }
        }
        return temp;
        
    }

    // Revision complete.
    // The simplex algorithm.
    // --------------Needs review----------------
    // _Track the basis variables used.
    // _Add support for '>=' and '=' constraints.
    public static void solve(double[][] tabStandard,boolean maximize,String[] comp) {
        //int p = 0;
        int[] nbrEetA = getNbrEetA(comp);
        double[][] sansArtif = null;
        //System.out.println(!arret(tabStandard)+" "+!arret2(tabStandard));

        while(true) {
            int indiceCol = maximize == true ? getIndiceMax(tabStandard[tabStandard.length-2]) : getIndiceMin(tabStandard[tabStandard.length-2]);
            int indiceLine = getMinLine(indiceCol, tabStandard);
            double pivot = tabStandard[indiceLine][indiceCol];
            
            System.out.println("intersection: " + indiceCol + " " + indiceLine);
            //System.out.println(tabStandard[1][0]/tabStandard[indiceLine][indiceCol]);
            for(int i = 0; i<tabStandard[indiceLine].length; i++) 
                tabStandard[indiceLine][i] /= pivot;
    
            System.out.println(displayTab(tabStandard));
            modifierBase(tabStandard[tabStandard.length-1],indiceCol,indiceLine);
    
            for(int i = 0; i<tabStandard.length-1; i++) {
                if(i == indiceLine)
                    continue;
    
                double colpivot = tabStandard[i][indiceCol];
    
                for(int j = 0; j<tabStandard[i].length; j++) {
                    tabStandard[i][j] -= (colpivot*tabStandard[indiceLine][j]);
                }
                
            }




            if(nbrEetA[1] > 0 && endArtificiel(tabStandard,nbrEetA) != null) {
                tabStandard = endArtificiel(tabStandard,nbrEetA);
                nbrEetA[1] = 0;
            }                

            System.out.println(displayTab(tabStandard));
            
            if(arret(tabStandard,maximize) || arret2(tabStandard,(maximize == true ? getIndiceMax(tabStandard[tabStandard.length-2]) : getIndiceMin(tabStandard[tabStandard.length-2]))))
                break;
        }
        
    }

    // Build the standard-form tableau for the objective and constraints.
    // nbrEetA[0]: number of slack/surplus variables.
    // nbrEetA[1]: number of artificial variables.
    // The third-to-last row contains the constant terms in the expression involving M.
    // The second-to-last row contains the coefficients of M.
    // The last row records the current basis.
    public static double[][] getFormeStandard(double[] varBasic, double[][] constraintsLeft, double[] constraintsRight, String[] comp, boolean maximize) {
        int[] nbrEetA = getNbrEetA(comp);
        double[][] tableau = new double[constraintsRight.length +  3][nbrEetA[0] + nbrEetA[1] + varBasic.length + 1];
        int indice = varBasic.length;
        double[][] tableau2 = getStandardEetA(comp);
        int beforeLastLine = 0;
        //System.out.println(displayTab(tableau2));

        for(int i = 0; i<constraintsLeft.length; i++) {
            for(int j = 0; j<constraintsLeft[i].length; j++)
                tableau[i][j] = constraintsLeft[i][j];
            
            for(int j = 0; j<tableau2[i].length; j++) 
                tableau[i][indice + j] = tableau2[i][j];
            
            tableau[i][tableau[i].length-1] = constraintsRight[i];
        }

        if(nbrEetA[1] > 0) { // If there are artificial variables.
            for(int i = 0; i < indice + nbrEetA[0] + 1; i++) {
                int val = i == (indice + nbrEetA[0]) ? tableau[0].length - 1 : i;
                for(int h = 0; h < nbrEetA[1]; h++)
                    tableau[tableau.length-2][val] += tableau[(tableau.length-4) - h][val];
            }
            tableau[tableau.length-2][tableau[0].length-1] *= -1;
            
            if(maximize == false) {
                for(int i = 0; i<tableau[0].length; i++)
                    tableau[tableau.length-2][i] *= -1;
            }
            
            beforeLastLine = 1;
        }

        for(int i = 0; i<varBasic.length; i++) 
            tableau[(tableau.length-2)-beforeLastLine][i] = varBasic[i];

        tableau[tableau.length-1] = constructBase(nbrEetA, tableau2, indice);
        return tableau;
    }

    // Revision complete.
    // Display the tableau.
    // The last row records the basis:
    // columns correspond to variables; each nonzero entry identifies a basic variable's row.
    //
    // --------------Needs review----------------
    // Display the basis variables (x1, x2, ..., S1, ...). (Done)
    public static String displayTab(double[][] tabNbr) {

        String tab = "";

        String tiret = "";

        for(int i = 0; i< getStringMax(tabNbr); i++) {
            tiret += "-";
        }
        
        for(int i = 0; i<tabNbr[0].length; i++) {
            tab += "+" + tiret + (i!=0?"-":"") + (i==(tabNbr[0].length-1)?"+":"");
        }
        tiret = tab;
        tab += "\n";
        for(int i = 0; i<tabNbr.length; i++) {
            for(int k = 0; k<tabNbr[i].length; k++){
                String temp2 = "";
                for(int h = 0; h<(getStringMax(tabNbr)-String.valueOf(tabNbr[i][k]).toCharArray().length); h++)
                    temp2 +=" ";
               tab += " "+tabNbr[i][k] + temp2 +"|";
            }
            tab += "\n" + (i == tabNbr.length-4 || i == tabNbr.length-2? tiret + "\n" : "");
        }

        return tab;
    }

    /*public static void getSolutionReasble(double[] fonction, double[][] contrainte) {

    }

    public static void loadSimplexe(double[] fonction) {

    }*/

    public static void main(String[] args) {
        double[] varBasic = { 5, 6 };
        double[][] varContraintesGauche = { { -1, 1 }, { 5, 3 }, { 0, 1 } };
        String[] comparaisons = { "<=","=", ">=" };
        double[] varContraintesDroite = { 4, 60, 5 };
        boolean maximize = false;
        System.out.println(displayTab(getFormeStandard(varBasic, varContraintesGauche, varContraintesDroite,comparaisons,maximize)));
        solve(getFormeStandard(varBasic, varContraintesGauche, varContraintesDroite,comparaisons,maximize),maximize,comparaisons);
        //System.out.println(arret2(getFormeStandard(varBasic, varContraintesGauche, varContraintesDroite),0));
        //System.out.println(displayTab(getStandardEetA(comparaisons)));

        double[][] suite = {
            {1,0,0,-0.2727272727,0.3636363636,0,0.2727272727,-0.3636363636,11.4545454545},
            {0,0,1,-0.49999999,0.49999999,-1,0.49999999,-0.49999999,12.99999999},

        };
    }
}