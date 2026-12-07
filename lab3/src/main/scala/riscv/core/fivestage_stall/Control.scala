// Copyright 2021 Howard Lau
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package riscv.core.fivestage_stall

import chisel3._
import riscv.Parameters

class Control extends Module {
  val io = IO(new Bundle {
    val jump_flag = Input(Bool())
    val rs1_id = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val rs2_id = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val rd_ex = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val reg_write_enable_ex = Input(Bool())
    val rd_mem = Input(UInt(Parameters.PhysicalRegisterAddrWidth))
    val reg_write_enable_mem = Input(Bool())

    val if2id_flush = Output(Bool())
    val id2ex_flush = Output(Bool())
    val pc_stall = Output(Bool())
    val if2id_stall = Output(Bool())
  })

  // Lab3(Stall)
  val hazard_flag = (io.rd_ex =/= 0.U && io.reg_write_enable_ex && (io.rd_ex === io.rs1_id || io.rd_ex === io.rs2_id)) ||
                         (io.rd_mem =/= 0.U && io.reg_write_enable_mem && (io.rd_mem === io.rs1_id || io.rd_mem === io.rs2_id))

  when(io.jump_flag){
    io.if2id_flush := true.B
    io.id2ex_flush := true.B
    io.pc_stall := false.B
    io.if2id_stall := false.B
  }.elsewhen(hazard_flag){
    io.if2id_flush := false.B
    io.id2ex_flush := true.B
    io.pc_stall := true.B
    io.if2id_stall := true.B
  }.otherwise{
    io.if2id_flush := false.B
    io.id2ex_flush := false.B
    io.pc_stall := false.B
    io.if2id_stall := false.B
  }
  // Lab3(Stall) End
}
