# MARS
MARS-LE extension with YuriAssembly Custom Language

 MARS is a lightweight interactive development environment (IDE) for programming in MIPS assembly language, intended for educational-level use with Patterson and Hennessy's Computer Organization and Design.
 MARS was developed by Pete Sanderson and Ken Vollmar and can be found at https://dpetersanderson.github.io/.

 This fork of MARS-LE is a research project undertaken by Ziahn Torres in December 2026, to create a simple custom Assembly Language with Yuri terminology and to maybe be easier to understand for future students than Mips.

 HOW TO USE YURI ASSEMBLY:

- open the "Mars.jar" file, specifically the one in this file and not another Mars.jar on your computer like Mars-before-mtf.jar

- Go to ‘Tools’ -> ‘Language Switcher’, then click on ‘Select Language’ and choose “Yuri Assembly”

- YuriAssembly.java is inside MARS-LE/mars/mips/instructions/customlangs

All Tests:

(Successfully Assemble)
* loading immediates 'le'
* adding/subtracting immediates/registers 'yuri,yura,scsr,scisr'
* adding/subtracting negative values
* jumping and linking 'gal'
* using $ra to return from jumping
* using 'poly' command on registers wtih only 1 adjacent neighbor
* saving the value of $ra into another register to save it and nest another jump-and-link inside of the code
  
(Prevent Assembling)
* using 'grrrl' to return even with invalid address inside $ra
* division by 0
* branching to labels that do not exist
