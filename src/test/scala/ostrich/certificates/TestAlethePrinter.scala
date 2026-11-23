/**
 * This file is part of Ostrich, an SMT solver for strings.
 *
 * Copyright (C) 2026 Philipp Ruemmer <ph_r@gmx.net>
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 * 
 * * Redistributions of source code must retain the above copyright notice, this
 *   list of conditions and the following disclaimer.
 * 
 * * Redistributions in binary form must reproduce the above copyright notice,
 *   this list of conditions and the following disclaimer in the documentation
 *   and/or other materials provided with the distribution.
 * 
 * * Neither the name of the authors nor the names of their
 *   contributors may be used to endorse or promote products derived from
 *   this software without specific prior written permission.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package ostrich.certificates

import ap.SimpleAPI
import SimpleAPI.ProverStatus
import ap.parameters.{GlobalSettings, Param}

import org.scalacheck.Properties

object TestAlethePrinter {
  val disjEq = """(set-logic QF_S)

(declare-const w String)

(assert (or (= w "abc") (= w "abd")))
(assert (str.in_re w (re.++ (str.to_re "ac") re.all)))

(check-sat)
"""

  val disjEqCert = """; Assumptions after simplification:
; ---------------------------------

(assume input_1 (and (str.in_re w (re.from_automaton
        "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))
    (or (= w "abd") (= w "abc"))))

; Further assumptions not needed in the proof:
; --------------------------------------------
; axioms_0

; Those formulas are unsatisfiable:
; ---------------------------------

; Begin of proof

(step t1 (cl (str.in_re w (re.from_automaton
        "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))
  :rule and :premises (input_1) :args (0))
(step t2 (cl (or (= w "abd") (= w "abc"))) :rule and :premises (input_1) :args
  (1))
(step t3 (cl (= w "abd") (= w "abc")) :rule or :premises (t2))

; BETA: splitting t3 gives:
(anchor :step t4)
  
  (assume t5 (= w "abd"))
  
  (step t6 (cl (= (str.in_re w (re.from_automaton
            "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))
        (str.in_re "abd" (re.from_automaton
            "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))))
    :rule g_eunif :premises (t5))
  (step t7 (cl (not (= (str.in_re w (re.from_automaton
              "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))
          (str.in_re "abd" (re.from_automaton
              "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))))
      (not (str.in_re w (re.from_automaton
            "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))
      (str.in_re "abd" (re.from_automaton
          "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))
    :rule equiv_pos2)
  (step t8 (cl (str.in_re "abd" (re.from_automaton
          "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))
    :rule resolution :premises (t6 t1 t7))
  (step t9 (cl (= (str.in_re "abd" (re.from_automaton
            "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))
        false)) :rule str_in_re_eval)
  (step t10 (cl (not false)) :rule false)
  (step t11 (cl (= (not false) (not (str.in_re "abd" (re.from_automaton
              "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))))
    :rule g_eunif :premises (t9))
  (step t12 (cl (not (str.in_re "abd" (re.from_automaton
            "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))))
    :rule eq_mp :premises (t10 t11))
  
  (step t13 (cl ) :rule resolution :premises (t12 t8))
  
(step t4 (cl (not (= w "abd"))) :rule subproof :discharge (t5))

; splitting t3, second case:
(step t14 (cl (= w "abc")) :rule resolution :premises (t3 t4))

(step t15 (cl (= (str.in_re w (re.from_automaton
          "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))
      (str.in_re "abc" (re.from_automaton
          "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))))
  :rule g_eunif :premises (t14))
(step t16 (cl (not (= (str.in_re w (re.from_automaton
            "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))
        (str.in_re "abc" (re.from_automaton
            "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))))
    (not (str.in_re w (re.from_automaton
          "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))
    (str.in_re "abc" (re.from_automaton
        "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))
  :rule equiv_pos2)
(step t17 (cl (str.in_re "abc" (re.from_automaton
        "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))
  :rule resolution :premises (t15 t1 t16))
(step t18 (cl (= (str.in_re "abc" (re.from_automaton
          "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))
      false)) :rule str_in_re_eval)
(step t19 (cl (not false)) :rule false)
(step t20 (cl (= (not false) (not (str.in_re "abc" (re.from_automaton
            "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };")))))
  :rule g_eunif :premises (t18))
(step t21 (cl (not (str.in_re "abc" (re.from_automaton
          "automaton aut { init s0; s0 -> s1 [97, 97]; s1 -> s2 [99, 99]; s2 -> s3 [0, 65535]; s3 -> s3 [0, 65535]; accepting s2, s3; };"))))
  :rule eq_mp :premises (t19 t20))

(step t22 (cl ) :rule resolution :premises (t21 t17))

; End of proof
"""

  val stringSettings =
    Param.STRING_THEORY_DESC.set(GlobalSettings.DEFAULT,
                                 "ostrich.OstrichStringTheory")

}

class TestAlethePrinter extends Properties("TestAlethePrinter") {

  import TestAlethePrinter._

  def checkProof(input : String, cert : String) : Boolean =
    SimpleAPI.withProver(enableAssert = true,
                         otherSettings = stringSettings) { p =>
      import p._

      setConstructProofs(true)
      execSMTLIB(input)

//      ???
//      println(aletheCertificateAsString())

      ??? == ProverStatus.Valid &&
      aletheCertificateAsString() == cert
    }

  property("disjEq") =
    checkProof(disjEq, disjEqCert)

}
