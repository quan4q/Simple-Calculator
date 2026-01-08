package com.example.simplecalculator

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.simplecalculator.databinding.FragmentMainBinding
import dev.androidbroadcast.vbpd.viewBinding
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Stack

class MainFragment: Fragment(R.layout.fragment_main) {

    private val binding: FragmentMainBinding by viewBinding(FragmentMainBinding::bind)
    var isTextAnAnswer: Boolean = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        binding.oneBtn.setOnClickListener {
            appendNumber(binding.oneBtn.text.toString())
        }
        binding.twoBtn.setOnClickListener {
            appendNumber(binding.twoBtn.text.toString())
        }
        binding.threeBtn.setOnClickListener {
            appendNumber(binding.threeBtn.text.toString())
        }
        binding.fourBtn.setOnClickListener {
            appendNumber(binding.fourBtn.text.toString())
        }
        binding.fiveBtn.setOnClickListener {
            appendNumber(binding.fiveBtn.text.toString())
        }
        binding.sixBtn.setOnClickListener {
            appendNumber(binding.sixBtn.text.toString())
        }
        binding.sevenBtn.setOnClickListener {
            appendNumber(binding.sevenBtn.text.toString())
        }
        binding.eightBtn.setOnClickListener {
            appendNumber(binding.eightBtn.text.toString())
        }
        binding.nineBtn.setOnClickListener {
            appendNumber(binding.nineBtn.text.toString())
        }
        binding.zeroBtn.setOnClickListener {
            appendNumber(binding.zeroBtn.text.toString())
        }

        binding.plusBtn.setOnClickListener {
            checkAndAppendOperator(binding.plusBtn.text.toString())
        }

        binding.minusBtn.setOnClickListener {
            checkAndAppendOperator(binding.minusBtn.text.toString())
        }

        binding.xBtn.setOnClickListener {
            checkAndAppendOperator(binding.xBtn.text.toString())
        }

        binding.divBtn.setOnClickListener {
            checkAndAppendOperator(binding.divBtn.text.toString())
        }

        binding.dotBtn.setOnClickListener {
            checkAndAppendOperator(binding.dotBtn.text.toString())
        }

        binding.equalsBtn.setOnClickListener {
            val lastSymbol = binding.expressionTv.text.lastOrNull() ?: "Nothing"

            val isOperatorOrBlank: Boolean = checkIsOperatorOrBlank(lastSymbol)
            val text = binding.expressionTv.text.toString()
            if(!isOperatorOrBlank && text != "На ноль делить нельзя!") {
                binding.expressionTv.text = doCalculations()
                isTextAnAnswer = true
            }
        }

        binding.ACBtn.setOnClickListener {
            binding.expressionTv.text = ""
            isTextAnAnswer = false
        }

        binding.deleteBtn.setOnClickListener {
            val text = binding.expressionTv.text.toString()
            if(binding.expressionTv.length() > 0 && text != "На ноль делить нельзя!"){
                binding.expressionTv.text = binding.expressionTv.text.dropLast(1)
                isTextAnAnswer = false
            }
            else if(text == "На ноль делить нельзя!"){
                binding.expressionTv.text = ""
            }
        }


        super.onViewCreated(view, savedInstanceState)
    }

    private fun doCalculations(): String{
        var expression: String = binding.expressionTv.text.toString()
        var numbersStack: Stack<BigDecimal> = Stack()
        var operatorsStack: Stack<Char> = Stack()
        var i: Int = 0

        while(i < expression.length){
            var number = ""
            while(expression[i].isDigit() || expression[i] == '.' || expression[i] == '-'){
                if(expression[i] == '-' && i == 0){
                    number += expression[i]
                    i++
                }
                else if(expression[i] == '-' && checkIsGoodOperatorForMinus(expression[i-1])){
                    number += expression[i]
                    i++
                }
                else if(expression[i] != '-') {
                    number += expression[i]
                    if (i + 1 == expression.length) {
                        break
                    } else {
                        i++
                    }
                }
                else{
                    break
                }
            }
            if(number != ""){
                numbersStack.push(number.toBigDecimal())
            }
            if(!expression[i].isDigit()){
                if(!operatorsStack.isEmpty) {
                    while (checkPriority(operatorsStack.peek()) >= checkPriority(expression[i])) {
                        val b: BigDecimal = numbersStack.pop()
                        val a: BigDecimal = numbersStack.pop()
                        val operator: Char = operatorsStack.pop()

                        if(operator == '/' && b == "0".toBigDecimal()){
                            return "На ноль делить нельзя!"
                        }
                        else {
                            numbersStack.push(calculate(a, b, operator))
                        }
                    }
                }
                operatorsStack.push(expression[i])
            }
            i++
        }

        while(!operatorsStack.isEmpty){
            val b: BigDecimal = numbersStack.pop()
            val a: BigDecimal = numbersStack.pop()
            val operator: Char = operatorsStack.pop()

            if(operator == '/' && b == "0".toBigDecimal()){
                return "На ноль делить нельзя!"
            }
            else {
                numbersStack.push(calculate(a, b, operator))
            }
        }

        val answer = numbersStack.pop()

        return if(answer == answer.toLong().toBigDecimal()){
            answer.toLong().toString()
        } else{
            answer.toString()
        }
    }

    private fun calculate(a: BigDecimal, b: BigDecimal, operator: Char): BigDecimal{
        return when(operator){
            '+' -> a.plus(b)
            '-' -> a.minus(b)
            '*' -> a.multiply(b)
            '/' -> a.divide(b, 10, RoundingMode.HALF_UP).stripTrailingZeros()
            else -> "0.0".toBigDecimal()
        }
    }

    private fun checkPriority(operator: Char): Int{
        return when(operator){
            '+', '-' -> 1
            '*', '/' -> 2
            else -> 0
        }
    }

    private fun appendNumber(numberToAppend: String) {
        if(isTextAnAnswer){
            binding.expressionTv.text = ""
            isTextAnAnswer = false
        }
        binding.expressionTv.append(numberToAppend)
    }

    private fun checkAndAppendOperator(operatorToAppend: String) {
        val text = binding.expressionTv.text.toString()
        if(text != "На ноль делить нельзя!") {
            val lastSymbol = binding.expressionTv.text.lastOrNull() ?: "Nothing"
            val preLastSymbol = if(text.length >=2) text[text.length - 2] else "Nothing"

            if (lastSymbol != "Nothing") {

                if (operatorToAppend == "-" && checkIsGoodOperatorForMinus(lastSymbol)) {
                    binding.expressionTv.append(operatorToAppend)
                    return
                }

                val isOperatorOrBlank: Boolean = checkIsOperatorOrBlank(lastSymbol)

                if (!isOperatorOrBlank) {
                    binding.expressionTv.append(operatorToAppend)
                    isTextAnAnswer = false
                } else if (!(lastSymbol == '-' && checkIsOperatorOrBlank(preLastSymbol))) {
                    binding.expressionTv.text = binding.expressionTv.text.dropLast(1)
                    binding.expressionTv.append(operatorToAppend)
                }
            }
        }
    }

    private fun checkIsGoodOperatorForMinus(lastSymbol: Any): Boolean = when(lastSymbol){
            "Nothing", '*', '/' -> true
            else -> false
    }

    private fun checkIsOperatorOrBlank(lastSymbol: Any): Boolean = when (lastSymbol) {
        '*', '/', '+', '.', '-', "Nothing" -> true
        else -> false
    }
}