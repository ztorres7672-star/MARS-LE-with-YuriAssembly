package mars.mips.instructions.customlangs;
    import mars.mips.hardware.*;
    import mars.*;
    import mars.util.*;
    import mars.mips.instructions.*;
    import mars.simulator.DelayedBranch;

public class YuriAssembly extends CustomAssembly{
    @Override
    public String getName(){
        return "Yuri Assembly";
    }

    @Override
    public String getDescription(){
        return "Assembly language with a Lavender twist";
    }

    private static void yuriJump(int targetAddress) {
        if (Globals.getSettings().getDelayedBranchingEnabled()) {
            DelayedBranch.register(targetAddress);
        } else {
            RegisterFile.setProgramCounter(targetAddress);
        }
    }

    @Override
    protected void populate(){
        instructionList.add(
                new BasicInstruction("yuri $t1,-100",
                        "Union of Register/Immediate : Changes $t1 by an immediate value",
                        BasicInstructionFormat.I_FORMAT,
                        "001000 fffff 00000 ssssssssssssssss",
                        // Basically: 001000 is addi opcode | the fffff stands for "first register" | the 00000 is where the register it is stored would go if it were addi
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                int[] operands = statement.getOperands();
                                int add1 = RegisterFile.getValue(operands[0]);
                                int add2 = operands[1] << 16 >> 16;
                                int sum = add1 + add2;
                                RegisterFile.updateRegister(operands[0], sum);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("yura $t1, $t2",
                        "Union of Register Adresses : Adds value of $t2 to $t1",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 010011",
                        // trying to make it so first reg is first and second reg is second
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                int[] operands = statement.getOperands();
                                int sum = RegisterFile.getValue(operands[0]);
                                sum += RegisterFile.getValue(operands[1]);
                                RegisterFile.updateRegister(operands[0], sum);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("scisr $t1,-100",
                        "Scissor with immediate : Subtract $t1 by an immediate value",
                        BasicInstructionFormat.I_FORMAT,
                        "001001 fffff 00000 ssssssssssssssss",
                        // Basically: 001000 is addi opcode | the fffff stands for "first register" | the 00000 is where the register it is stored would go if it were addi
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                int[] operands = statement.getOperands();
                                int reg = RegisterFile.getValue(operands[0]);
                                int imm = operands[1] << 16 >> 16;
                                RegisterFile.updateRegister(operands[0], reg-imm);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("scsr $t1, $t2",
                        "Scissor Registers : Subtracts value of $t2 from $t1",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000100010",
                        // trying to make it so first reg is first and second reg is second
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                int[] operands = statement.getOperands();
                                int diff = RegisterFile.getValue(operands[0]);
                                diff -= RegisterFile.getValue(operands[1]);
                                RegisterFile.updateRegister(operands[0], diff);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("mtf $t1, $t2, label1, label2",
                        "move on true/false : Jump to label1 if $t1 == $t2, Jump to label2 if $t1 != $t2",
                        BasicInstructionFormat.I_BRANCH_FORMAT,
                        "111011 fffff sssss tttttttt llllllll",
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                int[] operands = statement.getOperands();
                                if (RegisterFile.getValue(operands[0]) == RegisterFile.getValue(operands[1]))
                                {Globals.instructionSet.processBranch(operands[2]);}
                                else{Globals.instructionSet.processBranch(operands[3]);}
                            }
                        }));
        instructionList.add(
                new BasicInstruction("saph $t1",
                        "move $t1 into $a0",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 00100 fffff 00000 00000 100001",
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                int[] operands = statement.getOperands();
                                int val = RegisterFile.getValue(operands[0]);
                                RegisterFile.updateRegister(4, val);
                            }
                        }));
        // masc: multiply two registers, storing the result in the first.
        instructionList.add(
                new BasicInstruction("masc $t1, $t2",
                        "Multiply: store $t1 * $t2 in $t1",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 011000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                int f = RegisterFile.getValue(operands[0]);
                                int s = RegisterFile.getValue(operands[1]);
                                RegisterFile.updateRegister(operands[0], f * s);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("axe $t1, $t2",
                        "Divide: store the integer quotient $t1 / $t2 in $t1",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 011010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                int d1 = RegisterFile.getValue(operands[0]);
                                int d2 = RegisterFile.getValue(operands[1]);
                                if (d2 == 0) {
                                    throw new ProcessingException(statement, "Division by zero");
                                }
                                RegisterFile.updateRegister(operands[0], d1 / d2);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("fem $t1, $t2, -100",
                        "Remainder : Assigns $t1 the value of $t2 MOD (immediate)",
                        BasicInstructionFormat.I_FORMAT,
                        "001010 fffff sssss tttttttttttttttt",
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                int[] operands = statement.getOperands();
                                int s = RegisterFile.getValue(operands[1]);
                                int t = operands[2] << 16 >> 16;
                                RegisterFile.updateRegister(operands[0], s % t);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("poly $t1",
                        "Add this register and its neighbors, storing the sum in this register",
                        BasicInstructionFormat.R_FORMAT,
                        "111010 fffff 00000 00000 00000 000000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement)
                                    throws ProcessingException {

                                int destination = statement.getOperands()[0];
                                //$t(0-9)
                                int[] temporaries = {8, 9, 10, 11, 12, 13, 14, 15, 24, 25};
                                //$s(0-7)
                                int[] saved = {16, 17, 18, 19, 20, 21, 22, 23};
                                int[] group;
                                if ((destination >= 8 && destination <= 15) || destination == 24 || destination == 25) {
                                    group = temporaries;
                                } else if (destination >= 16 && destination <= 23) {
                                    group = saved;
                                } else {
                                    throw new ProcessingException(statement, "Incompatible Register");
                                }

                                int index = -1;
                                for (int i = 0; i < group.length; i++) {
                                    if (group[i] == destination) {
                                        index = i;
                                        break;
                                    }
                                }

                                // adding together adjacents
                                int sum = RegisterFile.getValue(destination);
                                if (index > 0) {sum += RegisterFile.getValue(group[index - 1]);}
                                if (index < group.length - 1) {sum += RegisterFile.getValue(group[index + 1]);}

                                RegisterFile.updateRegister(destination, sum);
                            }
                        }));
// gal: jump and save a return address in $ra.
        instructionList.add(
                new BasicInstruction("gal label",
                        "Jump and link: save the return address in $ra, then jump",
                        BasicInstructionFormat.J_FORMAT,
                        "000011 ffffffffffffffffffffffffff",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();

                                // During simulation, PC already points to the next instruction.
                                int nextPC = RegisterFile.getProgramCounter();
                                int returnAddress = nextPC;
                                if (Globals.getSettings().getDelayedBranchingEnabled()) {
                                    returnAddress += Instruction.INSTRUCTION_LENGTH;
                                }
                                RegisterFile.updateRegister(31, returnAddress);
                                // J-format stores the target address divided by four.
                                int targetAddress =
                                        (nextPC & 0xF0000000)
                                                | ((operands[0] & 0x03FFFFFF) << 2);
                                yuriJump(targetAddress);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("grrrl",
                        "Return: jump to the address stored in $ra",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 11111 00000 00000 00000 001000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {

                                yuriJump(RegisterFile.getValue(31));
                            }
                        }));
        instructionList.add(
                new BasicInstruction("syscall",
                        "Issue a system call : Execute the system call specified by value in $v0",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 00000 00000 00000 00000 001100",
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                Globals.instructionSet.findAndSimulateSyscall(RegisterFile.getValue(2), statement);
                            }
                        }));
        instructionList.add(
                new BasicInstruction("le $t1,-100",
                        "Load Immediate : Set $t1 to an immediate value",
                        BasicInstructionFormat.I_FORMAT,
                        "001001 00000 fffff ssssssssssssssss",
                        new SimulationCode()
                        {
                            public void simulate(ProgramStatement statement) throws ProcessingException
                            {
                                int[] operands = statement.getOperands();
                                int imm = operands[1] << 16 >> 16;
                                RegisterFile.updateRegister(operands[0], imm);
                            }
                        }));
        //// Necessary for la to work /////
        // Load an immediate into the upper 16 bits.
        instructionList.add(
                new BasicInstruction("lui $t1, 100",
                        "Load upper immediate",
                        BasicInstructionFormat.I_FORMAT,
                        "001111 00000 fffff ssssssssssssssss",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {

                                int[] operands = statement.getOperands();

                                RegisterFile.updateRegister(operands[0], (operands[1] & 0xFFFF) << 16);
                            }
                        }));

// Combine a register with an unsigned 16-bit immediate.
        instructionList.add(
                new BasicInstruction("ori $t1, $t2, 100",
                        "Bitwise OR with an unsigned immediate",
                        BasicInstructionFormat.I_FORMAT,
                        "001101 sssss fffff tttttttttttttttt",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {

                                int[] operands = statement.getOperands();

                                int source = RegisterFile.getValue(operands[1]);
                                int immediate = operands[2] & 0xFFFF;

                                RegisterFile.updateRegister(operands[0], source | immediate);
                            }
                        }));


    }

}